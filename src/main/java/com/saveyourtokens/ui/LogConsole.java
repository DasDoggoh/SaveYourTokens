package com.saveyourtokens.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Collapsible console that displays per-file conversion log lines. */
public class LogConsole extends VBox {

    private final TextArea textArea;
    private boolean collapsed = false;

    public LogConsole() {
        Label title = new Label("CONVERSION LOG");
        title.getStyleClass().add(StyleConstants.LOG_TITLE);

        Button toggleButton = new Button("▼");
        toggleButton.getStyleClass().add(StyleConstants.BUTTON_GHOST);
        toggleButton.setOnAction(e -> toggle(toggleButton));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, title, spacer, toggleButton);
        header.getStyleClass().add(StyleConstants.LOG_HEADER);
        header.setAlignment(Pos.CENTER_LEFT);

        textArea = new TextArea();
        textArea.getStyleClass().add(StyleConstants.LOG_TEXT_AREA);
        textArea.setEditable(false);
        textArea.setWrapText(false);
        VBox.setVgrow(textArea, Priority.ALWAYS);

        getChildren().addAll(header, textArea);
        setMinHeight(80);
    }

    /** Appends a single log line, auto-scrolling to the bottom. */
    public void appendLine(String line) {
        textArea.appendText(line + "\n");
    }

    private void toggle(Button button) {
        collapsed = !collapsed;
        textArea.setVisible(!collapsed);
        textArea.setManaged(!collapsed);
        button.setText(collapsed ? "▶" : "▼");
    }
}
