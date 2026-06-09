package com.saveyourtokens.conversion.stage;

import com.saveyourtokens.conversion.pdf.VectorContentDetector;
import com.saveyourtokens.io.ImageExporter;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.DocumentStructure;
import com.saveyourtokens.model.element.ImageElement;
import com.saveyourtokens.util.FileUtil;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Extracts visual content from the PDF in two ways:
 * <ol>
 *   <li>Embedded raster images (PDImageXObject) found in each page's resource dictionary.</li>
 *   <li>Full-page renders for pages whose embedded images cover a significant portion of the
 *       page area — these are likely diagram or figure pages.</li>
 * </ol>
 * Small decorative images (below 50×50 px) are skipped to avoid noise.
 */
public class ImageExtractionStage implements PipelineStage {

    private static final int MIN_IMAGE_DIMENSION = 50;
    private static final float PAGE_RENDER_DPI = 150f;

    @Override
    public DocumentStructure process(PDDocument doc, DocumentStructure structure, ConversionJob job)
            throws IOException {
        if (job.isCancelled()) return structure;

        Path outputDir = job.getOutputDir();
        String pdfBase = FileUtil.replaceExtension(
                job.getPdfPath().getFileName().toString(), "");

        PDFRenderer renderer = new PDFRenderer(doc);
        int imageCounter = 0;

        for (int i = 0; i < doc.getNumberOfPages(); i++) {
            if (job.isCancelled()) break;

            PDPage page = doc.getPage(i);
            int pageNumber = i + 1;
            PDResources resources = page.getResources();
            if (resources == null) continue;

            int embeddedCount = 0;
            for (var name : resources.getXObjectNames()) {
                var xobj = resources.getXObject(name);
                if (!(xobj instanceof PDImageXObject img)) continue;

                BufferedImage image;
                try {
                    image = img.getImage();
                } catch (IOException e) {
                    continue; // skip unreadable images
                }

                if (image.getWidth() < MIN_IMAGE_DIMENSION
                        || image.getHeight() < MIN_IMAGE_DIMENSION) {
                    continue;
                }

                imageCounter++;
                embeddedCount++;
                String baseName = pdfBase + "-p" + pageNumber + "-img" + imageCounter;
                try {
                    Path saved = ImageExporter.save(image, outputDir, baseName);
                    double yPos = pageNumber * 1000.0 + embeddedCount; // approximate ordering
                    structure.add(new ImageElement(pageNumber, yPos, saved, "Figure " + imageCounter));
                } catch (IOException e) {
                    // Non-fatal; continue with remaining images
                }
            }

            // Render the page as a PNG when it contains embedded images or significant
            // vector graphics (diagrams, charts, flowcharts drawn as paths).
            boolean hasVector = false;
            try {
                hasVector = new VectorContentDetector().hasSignificantContent(page);
            } catch (IOException e) {
                // non-fatal; skip vector detection for this page
            }
            if (embeddedCount >= 3 || hasVector) {
                imageCounter++;
                String baseName = pdfBase + "-p" + pageNumber + "-page";
                try {
                    BufferedImage pageImg = renderer.renderImageWithDPI(i, PAGE_RENDER_DPI, ImageType.RGB);
                    Path saved = ImageExporter.save(pageImg, outputDir, baseName);
                    double yPos = pageNumber * 1000.0 + 999;
                    structure.add(new ImageElement(pageNumber, yPos, saved, "Page " + pageNumber + " render"));
                } catch (IOException e) {
                    // Non-fatal
                }
            }
        }

        return structure;
    }
}
