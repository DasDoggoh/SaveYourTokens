package com.saveyourtokens.ui;

import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.ConversionStatus;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.file.Files;

/** Custom list cell that renders a ConversionJob as a styled file row. */
public class FileListCell extends ListCell<ConversionJob> {

    private final HBox container;
    private final Label fileNameLabel;
    private final Label metaLabel;
    private final Label statusLabel;
    private final ProgressBar progressBar;

    public FileListCell() {
        fileNameLabel = new Label();
        fileNameLabel.getStyleClass().add(StyleConstants.FILE_NAME_LABEL);
        fileNameLabel.setMaxWidth(500);
        fileNameLabel.setTextOverrun(OverrunStyle.ELLIPSIS);

        metaLabel = new Label();
        metaLabel.getStyleClass().add(StyleConstants.FILE_META_LABEL);

        VBox textBox = new VBox(2, fileNameLabel, metaLabel);
        textBox.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("○");
        statusLabel.getStyleClass().add(StyleConstants.STATUS_PENDING);
        statusLabel.setMinWidth(24);
        statusLabel.setAlignment(Pos.CENTER);

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(110);
        progressBar.setVisible(false);
        progressBar.setManaged(false);

        Button removeButton = new Button("✕");
        removeButton.getStyleClass().add(StyleConstants.BUTTON_GHOST);
        removeButton.setOnAction(e -> {
            ConversionJob job = getItem();
            if (job != null) getListView().getItems().remove(job);
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        container = new HBox(12, textBox, spacer, progressBar, statusLabel, removeButton);
        container.getStyleClass().add(StyleConstants.FILE_CELL);
        container.setAlignment(Pos.CENTER_LEFT);

        setPadding(new Insets(3, 0, 3, 0));
        setStyle("-fx-background-color: transparent;");
    }

    @Override
    protected void updateItem(ConversionJob job, boolean empty) {
        super.updateItem(job, empty);

        if (empty || job == null) {
            setGraphic(null);
            return;
        }

        fileNameLabel.setText(job.getPdfPath().getFileName().toString());
        metaLabel.setText(formatFileSize(job));
        applyStatus(job.getStatus());

        job.statusProperty().addListener((obs, oldVal, newStatus) -> applyStatus(newStatus));
        job.progressProperty().addListener((obs, oldVal, newProg) ->
                progressBar.setProgress(newProg.doubleValue()));

        setGraphic(container);
    }

    private void applyStatus(ConversionStatus status) {
        statusLabel.getStyleClass().removeAll(
                StyleConstants.STATUS_DONE, StyleConstants.STATUS_FAILED,
                StyleConstants.STATUS_PENDING, StyleConstants.STATUS_RUNNING);

        switch (status) {
            case PENDING -> {
                statusLabel.setText("○");
                statusLabel.getStyleClass().add(StyleConstants.STATUS_PENDING);
                setProgressBarVisible(false);
            }
            case RUNNING -> {
                statusLabel.setText("⋯");
                statusLabel.getStyleClass().add(StyleConstants.STATUS_RUNNING);
                setProgressBarVisible(true);
                progressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
            }
            case DONE -> {
                statusLabel.setText("✓");
                statusLabel.getStyleClass().add(StyleConstants.STATUS_DONE);
                setProgressBarVisible(false);
            }
            case FAILED -> {
                statusLabel.setText("✗");
                statusLabel.getStyleClass().add(StyleConstants.STATUS_FAILED);
                setProgressBarVisible(false);
            }
            case CANCELLED -> {
                statusLabel.setText("—");
                statusLabel.getStyleClass().add(StyleConstants.STATUS_PENDING);
                setProgressBarVisible(false);
            }
        }
    }

    private void setProgressBarVisible(boolean visible) {
        progressBar.setVisible(visible);
        progressBar.setManaged(visible);
    }

    private String formatFileSize(ConversionJob job) {
        try {
            long bytes = Files.size(job.getPdfPath());
            if (bytes < 1024) return bytes + " B";
            if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
            return String.format("%.1f MB", bytes / (1024.0 * 1024));
        } catch (IOException e) {
            return "";
        }
    }
}
