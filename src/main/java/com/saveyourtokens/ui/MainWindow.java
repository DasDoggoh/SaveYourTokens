package com.saveyourtokens.ui;

import com.saveyourtokens.concurrency.ConversionExecutor;
import com.saveyourtokens.concurrency.ProgressEvent;
import com.saveyourtokens.config.AppConfig;
import com.saveyourtokens.config.AppConfigPersistence;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.ConversionStatus;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

/**
 * Builds the root scene graph and wires all UI components together.
 * Owns the ConversionExecutor and handles ProgressEvents from worker threads.
 */
public class MainWindow {

    private final Stage stage;
    private final AppConfig config;
    private final ConversionExecutor executor;

    private FileListView fileListView;
    private ActionBar actionBar;
    private LogConsole logConsole;
    private Path outputDirectory;

    public MainWindow(Stage stage) {
        this.stage = stage;
        this.config = AppConfigPersistence.load();
        this.executor = new ConversionExecutor(config);
    }

    public BorderPane buildRoot() {
        BorderPane root = new BorderPane();

        root.setTop(buildHeader());
        root.setCenter(buildCenter());
        root.setBottom(buildActionBar());

        return root;
    }

    // ── Header ──────────────────────────────────────────────────────────────

    private VBox buildHeader() {
        Label title = new Label("SaveYourTokens");
        title.getStyleClass().add(StyleConstants.APP_TITLE);

        Label subtitle = new Label("Convert PDF files to clean Markdown for LLM consumption");
        subtitle.getStyleClass().add(StyleConstants.APP_SUBTITLE);

        VBox header = new VBox(4, title, subtitle);
        header.getStyleClass().add(StyleConstants.APP_HEADER);
        return header;
    }

    // ── Center ───────────────────────────────────────────────────────────────

    private SplitPane buildCenter() {
        fileListView = new FileListView();
        DropZone dropZone = new DropZone(fileListView);

        logConsole = new LogConsole();

        SplitPane split = new SplitPane(dropZone, logConsole);
        split.setOrientation(Orientation.VERTICAL);
        split.setDividerPositions(0.72);
        BorderPane.setMargin(split, new Insets(0, 16, 0, 16));
        return split;
    }

    // ── Action bar ───────────────────────────────────────────────────────────

    private ActionBar buildActionBar() {
        actionBar = new ActionBar(
                this::handleAddFiles,
                this::handleSaveTo,
                this::handleConvert,
                this::handleClear,
                config.isIncludeImages(),
                (obs, oldVal, newVal) -> {
                    config.setIncludeImages(newVal);
                    AppConfigPersistence.save(config);
                });
        return actionBar;
    }

    // ── Handlers ─────────────────────────────────────────────────────────────

    private void handleAddFiles() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select PDF Files");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf", "*.PDF"));

        List<File> files = chooser.showOpenMultipleDialog(stage);
        if (files == null) return;

        for (File file : files) {
            ConversionJob job = new ConversionJob(file.toPath());
            if (outputDirectory != null) job.setOutputDir(outputDirectory);
            fileListView.addJob(job);
        }
    }

    private void handleSaveTo() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Output Directory");
        File dir = chooser.showDialog(stage);
        if (dir == null) return;

        outputDirectory = dir.toPath();
        actionBar.setOutputPath(outputDirectory);
        // Propagate to any jobs already in the list
        fileListView.getJobs().forEach(job -> job.setOutputDir(outputDirectory));
    }

    private void handleConvert() {
        if (outputDirectory == null) {
            showWarning("No Output Folder", "Please click \"Save To…\" to select an output folder first.");
            return;
        }

        List<ConversionJob> pending = fileListView.getJobs().stream()
                .filter(j -> j.getStatus() == ConversionStatus.PENDING)
                .toList();

        if (pending.isEmpty()) {
            showWarning("Nothing to Convert",
                    "Add PDF files to the list. Files already converted are shown with a checkmark.");
            return;
        }

        pending.forEach(job -> job.setOutputDir(outputDirectory));
        actionBar.setConverting(true, pending.size());

        executor.submitAll(pending, this::onProgressEvent);
    }

    private void handleClear() {
        fileListView.clearCompleted();
    }

    // ── Progress handling ─────────────────────────────────────────────────────

    private void onProgressEvent(ProgressEvent event) {
        event.job().setStatus(event.newStatus());
        logConsole.appendLine(event.logLine());

        long done = fileListView.getJobs().stream()
                .filter(j -> j.getStatus() == ConversionStatus.DONE
                          || j.getStatus() == ConversionStatus.FAILED
                          || j.getStatus() == ConversionStatus.CANCELLED)
                .count();
        int total = fileListView.getJobs().size();
        actionBar.updateProgress((int) done, total);
    }

    // ── Utilities ─────────────────────────────────────────────────────────────

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.initOwner(stage);
        alert.showAndWait();
    }
}
