package com.saveyourtokens.ui;

import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.nio.file.Path;

/** Bottom toolbar containing file management controls and the primary Convert action. */
public class ActionBar extends HBox {

    private final Label outputPathLabel;
    private final ProgressBar aggregateProgress;
    private final Label progressCountLabel;
    private final Button convertButton;
    private final CheckBox includeImagesCheckBox;

    public ActionBar(
            Runnable onAddFiles,
            Runnable onSaveTo,
            Runnable onConvert,
            Runnable onClear,
            boolean includeImagesDefault,
            javafx.beans.value.ChangeListener<Boolean> onIncludeImagesChanged) {

        getStyleClass().add(StyleConstants.ACTION_BAR);
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(10);
        setPadding(new Insets(12, 20, 16, 20));

        Button addButton = new Button("Add Files");
        addButton.setOnAction(e -> onAddFiles.run());

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> onClear.run());

        Region leftSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);

        outputPathLabel = new Label("No output folder selected");
        outputPathLabel.getStyleClass().add(StyleConstants.OUTPUT_PATH_LABEL);
        outputPathLabel.setMaxWidth(320);
        outputPathLabel.setTextOverrun(javafx.scene.control.OverrunStyle.LEADING_ELLIPSIS);

        Button saveToButton = new Button("Save To…");
        saveToButton.setOnAction(e -> onSaveTo.run());

        includeImagesCheckBox = new CheckBox("Include images");
        includeImagesCheckBox.setSelected(includeImagesDefault);
        includeImagesCheckBox.selectedProperty().addListener(onIncludeImagesChanged);

        Separator sep = new Separator(Orientation.VERTICAL);
        sep.setPrefHeight(24);

        aggregateProgress = new ProgressBar(0);
        aggregateProgress.setPrefWidth(100);
        aggregateProgress.setVisible(false);
        aggregateProgress.setManaged(false);

        progressCountLabel = new Label();
        progressCountLabel.getStyleClass().add(StyleConstants.FILE_META_LABEL);
        progressCountLabel.setVisible(false);
        progressCountLabel.setManaged(false);

        convertButton = new Button("Convert");
        convertButton.getStyleClass().add(StyleConstants.BUTTON_PRIMARY);
        convertButton.setOnAction(e -> onConvert.run());

        getChildren().addAll(
                addButton, clearButton,
                leftSpacer,
                includeImagesCheckBox,
                outputPathLabel, saveToButton,
                sep,
                aggregateProgress, progressCountLabel,
                convertButton);
    }

    public void setOutputPath(Path path) {
        outputPathLabel.setText(path.toString());
    }

    public void setConverting(boolean converting, int totalFiles) {
        convertButton.setDisable(converting);
        setProgressVisible(converting);
        if (converting) {
            progressCountLabel.setText("0 / " + totalFiles);
            aggregateProgress.setProgress(0);
        }
    }

    public void updateProgress(int done, int total) {
        if (total == 0) return;
        double fraction = (double) done / total;
        aggregateProgress.setProgress(fraction);
        progressCountLabel.setText(done + " / " + total);
        if (done >= total) {
            convertButton.setDisable(false);
        }
    }

    private void setProgressVisible(boolean visible) {
        aggregateProgress.setVisible(visible);
        aggregateProgress.setManaged(visible);
        progressCountLabel.setVisible(visible);
        progressCountLabel.setManaged(visible);
    }
}
