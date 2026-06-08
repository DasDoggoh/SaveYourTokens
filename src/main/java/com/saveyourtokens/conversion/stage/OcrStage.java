package com.saveyourtokens.conversion.stage;

import com.saveyourtokens.conversion.pdf.OcrAvailability;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.DocumentStructure;
import com.saveyourtokens.model.element.DocumentElement;
import com.saveyourtokens.model.element.HeadingElement;
import com.saveyourtokens.model.element.OcrTextElement;
import com.saveyourtokens.model.element.ParagraphElement;
import net.sourceforge.tess4j.Tesseract;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

import java.awt.image.BufferedImage;

/**
 * Runs OCR via Tess4J on pages that yielded no extractable text (scanned pages).
 * This stage is skipped when Tesseract is not installed on the system PATH.
 */
public class OcrStage implements PipelineStage {

    private static final float OCR_DPI = 300f;

    @Override
    public DocumentStructure process(PDDocument doc, DocumentStructure structure, ConversionJob job)
            throws Exception {
        if (!OcrAvailability.isAvailable()) return structure;

        PDFRenderer renderer = new PDFRenderer(doc);
        Tesseract tesseract = new Tesseract();

        for (int i = 0; i < doc.getNumberOfPages(); i++) {
            if (job.isCancelled()) break;

            int pageNumber = i + 1;
            if (pageHasText(structure, pageNumber)) continue;

            BufferedImage pageImage = renderer.renderImageWithDPI(i, OCR_DPI, ImageType.GRAY);
            String text;
            try {
                text = tesseract.doOCR(pageImage);
            } catch (Exception e) {
                continue; // OCR failure on one page should not abort the whole job
            }

            if (text != null && !text.isBlank()) {
                structure.add(new OcrTextElement(pageNumber, 0.0, text.strip()));
            }
        }

        return structure;
    }

    private boolean pageHasText(DocumentStructure structure, int pageNumber) {
        return structure.getElements().stream().anyMatch(el ->
                el.pageNumber() == pageNumber
                && (el instanceof ParagraphElement || el instanceof HeadingElement));
    }
}
