package com.saveyourtokens.conversion.pdf;

import org.apache.pdfbox.contentstream.PDFStreamEngine;
import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.pdmodel.PDPage;

import java.io.IOException;
import java.util.List;

/**
 * Scans a page's content stream to determine whether it contains vector
 * graphics (diagrams, charts, figures) that should be captured as a page render.
 *
 * Three independent signals, any one of which triggers a render:
 *  - Any Bezier curve (c/v/y): arrows, rounded shapes, circles.
 *  - Any fill operation (f/B/etc.): filled nodes, shaded boxes.
 *  - More than 3 subpaths (m/re): even a small diagram of a few rectangles
 *    exceeds this; only a completely path-free page does not.
 *
 * Pure text pages in typical PDFs have zero path operations and are never
 * rendered. Pages with any drawn content — table borders, diagrams, figures —
 * are rendered so that the LLM consumer receives the full visual context.
 */
public class VectorContentDetector extends PDFStreamEngine {

    private int subpathCount;
    private int fillCount;
    private boolean hasCurves;

    public boolean hasSignificantContent(PDPage page) throws IOException {
        subpathCount = 0;
        fillCount = 0;
        hasCurves = false;
        processPage(page);
        return hasCurves || fillCount > 0 || subpathCount > 3;
    }

    @Override
    protected void processOperator(Operator operator, List<COSBase> operands) throws IOException {
        switch (operator.getName()) {
            case "m", "re" -> subpathCount++;
            case "c", "v", "y"  -> hasCurves = true;
            case "f", "F", "f*", "b", "b*", "B", "B*" -> fillCount++;
        }
        // Always delegate so Do/BT/q etc. are processed, enabling Form XObject traversal.
        super.processOperator(operator, operands);
    }
}
