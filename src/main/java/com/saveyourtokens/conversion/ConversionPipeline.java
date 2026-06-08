package com.saveyourtokens.conversion;

import com.saveyourtokens.config.AppConfig;
import com.saveyourtokens.conversion.markdown.MarkdownSerializer;
import com.saveyourtokens.conversion.stage.*;
import com.saveyourtokens.io.MarkdownWriter;
import com.saveyourtokens.io.PdfLoader;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.ConversionResult;
import com.saveyourtokens.model.DocumentStructure;
import com.saveyourtokens.util.FileUtil;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates the five-stage conversion pipeline for a single PDF file.
 * Stages are applied in sequence; each receives the accumulated DocumentStructure
 * from the previous stage and may modify it before passing it along.
 */
public class ConversionPipeline {

    private final AppConfig config;

    public ConversionPipeline(AppConfig config) {
        this.config = config;
    }

    private List<PipelineStage> buildStages() {
        List<PipelineStage> list = new ArrayList<>();
        list.add(new TextExtractionStage());
        list.add(new TableExtractionStage());
        if (config.isIncludeImages()) {
            list.add(new ImageExtractionStage());
        }
        if (config.isOcrEnabled()) {
            list.add(new OcrStage());
        }
        list.add(new StructureAssemblerStage());
        return List.copyOf(list);
    }

    /**
     * Converts the PDF described by {@code job} and writes the resulting .md file
     * to {@code job.getOutputDir()}.
     *
     * @throws java.util.concurrent.CancellationException if the job was cancelled mid-run
     * @throws org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException if the PDF is encrypted
     */
    public ConversionResult convert(ConversionJob job) throws Exception {
        Instant start = Instant.now();
        List<String> warnings = new ArrayList<>();

        try (PDDocument doc = PdfLoader.open(job.getPdfPath())) {
            DocumentStructure structure = new DocumentStructure();

            for (PipelineStage stage : buildStages()) {
                if (job.isCancelled()) {
                    throw new java.util.concurrent.CancellationException("Cancelled by user");
                }
                structure = stage.process(doc, structure, job);
            }

            Path outputDir = job.getOutputDir();
            String mdFilename = FileUtil.replaceExtension(
                    job.getPdfPath().getFileName().toString(), ".md");
            Path outputPath = outputDir.resolve(mdFilename);

            String markdown = new MarkdownSerializer(outputDir).serialize(structure);
            MarkdownWriter.write(markdown, outputPath);

            return new ConversionResult(job, markdown, warnings, Duration.between(start, Instant.now()));
        }
    }
}
