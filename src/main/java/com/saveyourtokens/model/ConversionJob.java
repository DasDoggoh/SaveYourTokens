package com.saveyourtokens.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.nio.file.Path;

/**
 * Represents a single PDF-to-Markdown conversion task, including its observable
 * state for live UI binding. All property writes after submission must happen
 * on the JavaFX Application Thread.
 */
public class ConversionJob {

    private final Path pdfPath;
    private final ObjectProperty<Path> outputDir = new SimpleObjectProperty<>();
    private final ObjectProperty<ConversionStatus> status =
            new SimpleObjectProperty<>(ConversionStatus.PENDING);
    private final DoubleProperty progress = new SimpleDoubleProperty(0.0);
    private volatile boolean cancelled = false;

    public ConversionJob(Path pdfPath) {
        this.pdfPath = pdfPath;
    }

    public Path getPdfPath() {
        return pdfPath;
    }

    public Path getOutputDir() {
        return outputDir.get();
    }

    public void setOutputDir(Path dir) {
        outputDir.set(dir);
    }

    public ObjectProperty<Path> outputDirProperty() {
        return outputDir;
    }

    public ConversionStatus getStatus() {
        return status.get();
    }

    public void setStatus(ConversionStatus s) {
        status.set(s);
    }

    public ObjectProperty<ConversionStatus> statusProperty() {
        return status;
    }

    public double getProgress() {
        return progress.get();
    }

    public void setProgress(double p) {
        progress.set(p);
    }

    public DoubleProperty progressProperty() {
        return progress;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }

    @Override
    public String toString() {
        return "ConversionJob{" + pdfPath.getFileName() + ", " + getStatus() + "}";
    }
}
