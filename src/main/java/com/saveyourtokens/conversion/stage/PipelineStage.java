package com.saveyourtokens.conversion.stage;

import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.DocumentStructure;
import org.apache.pdfbox.pdmodel.PDDocument;

/**
 * A single step in the conversion pipeline. Stages are applied in sequence by
 * {@link com.saveyourtokens.conversion.ConversionPipeline}. Each stage receives the
 * accumulated {@link DocumentStructure} and may add, remove, or replace elements before
 * returning it. Returning a new {@code DocumentStructure} instance is also valid (as
 * StructureAssemblerStage does when it sorts and rebuilds the element list).
 */
@FunctionalInterface
public interface PipelineStage {

    /**
     * @param doc       the open PDDocument for this conversion job
     * @param structure the document structure accumulated so far
     * @param job       the conversion job (for cancellation checks and metadata)
     * @return the updated (or replaced) document structure
     */
    DocumentStructure process(PDDocument doc, DocumentStructure structure, ConversionJob job)
            throws Exception;
}
