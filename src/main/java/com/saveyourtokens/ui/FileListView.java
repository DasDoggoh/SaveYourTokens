package com.saveyourtokens.ui;

import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.ConversionStatus;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;

/** Observable list view of ConversionJob instances with duplicate-safe add semantics. */
public class FileListView extends ListView<ConversionJob> {

    public FileListView() {
        getStyleClass().add(StyleConstants.FILE_LIST_VIEW);
        setCellFactory(lv -> new FileListCell());
        setPlaceholder(null); // Empty state handled by DropZone overlay
    }

    /**
     * Adds a job only if no existing job targets the same PDF path.
     */
    public void addJob(ConversionJob job) {
        boolean duplicate = getItems().stream()
                .anyMatch(j -> j.getPdfPath().equals(job.getPdfPath()));
        if (!duplicate) {
            getItems().add(job);
        }
    }

    public ObservableList<ConversionJob> getJobs() {
        return getItems();
    }

    /** Removes all jobs that are no longer PENDING (completed, failed, or cancelled). */
    public void clearCompleted() {
        getItems().removeIf(j -> j.getStatus() != ConversionStatus.PENDING);
    }
}
