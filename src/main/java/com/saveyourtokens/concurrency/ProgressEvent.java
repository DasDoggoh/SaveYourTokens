package com.saveyourtokens.concurrency;

import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.ConversionStatus;

/**
 * Published by a worker thread to the JavaFX Application Thread via Platform.runLater()
 * to report status changes and log messages for a specific conversion job.
 */
public record ProgressEvent(
        ConversionJob job,
        ConversionStatus newStatus,
        String logLine,
        double progress
) {}
