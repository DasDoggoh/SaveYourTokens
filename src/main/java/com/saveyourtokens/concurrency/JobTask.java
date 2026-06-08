package com.saveyourtokens.concurrency;

import com.saveyourtokens.conversion.ConversionPipeline;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.ConversionResult;
import com.saveyourtokens.model.ConversionStatus;
import javafx.application.Platform;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;

/**
 * Wraps a single conversion job as a {@link Callable} for submission to the thread pool.
 * Progress events are published to the JavaFX Application Thread via {@link Platform#runLater}.
 */
public class JobTask implements Callable<ConversionResult> {

    private final ConversionJob job;
    private final ConversionPipeline pipeline;
    private final Consumer<ProgressEvent> progressCallback;

    public JobTask(ConversionJob job, ConversionPipeline pipeline,
                   Consumer<ProgressEvent> progressCallback) {
        this.job = job;
        this.pipeline = pipeline;
        this.progressCallback = progressCallback;
    }

    @Override
    public ConversionResult call() throws Exception {
        emit(ConversionStatus.RUNNING,
                "Converting: " + job.getPdfPath().getFileName(), 0.0);
        try {
            ConversionResult result = pipeline.convert(job);
            emit(ConversionStatus.DONE,
                    "Done (" + result.elapsed().toMillis() + " ms): "
                    + job.getPdfPath().getFileName(), 1.0);
            return result;
        } catch (CancellationException e) {
            emit(ConversionStatus.CANCELLED, "Cancelled: " + job.getPdfPath().getFileName(), 0.0);
            throw e;
        } catch (InvalidPasswordException e) {
            emit(ConversionStatus.FAILED,
                    "Failed (encrypted PDF): " + job.getPdfPath().getFileName(), 0.0);
            throw e;
        } catch (Exception e) {
            String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            emit(ConversionStatus.FAILED,
                    "Failed (" + msg + "): " + job.getPdfPath().getFileName(), 0.0);
            throw e;
        }
    }

    private void emit(ConversionStatus status, String logLine, double progress) {
        ProgressEvent event = new ProgressEvent(job, status, logLine, progress);
        Platform.runLater(() -> progressCallback.accept(event));
    }
}
