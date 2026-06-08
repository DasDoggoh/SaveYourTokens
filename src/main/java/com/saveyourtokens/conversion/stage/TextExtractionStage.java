package com.saveyourtokens.conversion.stage;

import com.saveyourtokens.conversion.pdf.FormattingAwarePDFStripper;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.DocumentStructure;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.StringWriter;

/**
 * Extracts all text from each PDF page using a formatting-aware stripper that
 * preserves bold/italic attributes and font size, producing ParagraphElements.
 */
public class TextExtractionStage implements PipelineStage {

    @Override
    public DocumentStructure process(PDDocument doc, DocumentStructure structure, ConversionJob job)
            throws Exception {
        FormattingAwarePDFStripper stripper = new FormattingAwarePDFStripper(structure);
        // The stripper populates the DocumentStructure directly; discard the text String.
        stripper.writeText(doc, new StringWriter());
        return structure;
    }
}
