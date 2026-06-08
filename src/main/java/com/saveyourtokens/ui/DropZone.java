package com.saveyourtokens.ui;

import com.saveyourtokens.model.ConversionJob;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A StackPane that serves as both the drag-and-drop target and the container for
 * the FileListView. An empty-state hint label is overlaid when the list is empty.
 */
public class DropZone extends StackPane {

    public DropZone(FileListView fileListView) {
        getStyleClass().add(StyleConstants.DROP_ZONE);
        setPadding(new Insets(8));
        VBox.setVgrow(this, Priority.ALWAYS);

        Label hint = new Label("Drop PDF files here or click \"Add Files\"");
        hint.getStyleClass().add(StyleConstants.DROP_HINT);
        hint.setAlignment(Pos.CENTER);
        hint.visibleProperty().bind(Bindings.isEmpty(fileListView.getItems()));

        getChildren().addAll(fileListView, hint);

        wireDropHandlers(fileListView);
    }

    private void wireDropHandlers(FileListView fileListView) {
        setOnDragOver(event -> {
            if (event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY);
                if (!getStyleClass().contains(StyleConstants.DRAG_OVER)) {
                    getStyleClass().add(StyleConstants.DRAG_OVER);
                }
            }
            event.consume();
        });

        setOnDragExited(event -> {
            getStyleClass().remove(StyleConstants.DRAG_OVER);
            event.consume();
        });

        setOnDragDropped(event -> {
            getStyleClass().remove(StyleConstants.DRAG_OVER);
            Dragboard db = event.getDragboard();
            boolean accepted = false;
            if (db.hasFiles()) {
                db.getFiles().stream()
                        .filter(f -> f.getName().toLowerCase().endsWith(".pdf"))
                        .forEach(f -> fileListView.addJob(new ConversionJob(f.toPath())));
                accepted = true;
            }
            event.setDropCompleted(accepted);
            event.consume();
        });
    }
}
