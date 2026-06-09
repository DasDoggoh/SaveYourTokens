package com.saveyourtokens.conversion.pdf;

import org.apache.pdfbox.contentstream.PDFStreamEngine;
import org.apache.pdfbox.contentstream.operator.Operator;
import org.apache.pdfbox.cos.COSBase;
import org.apache.pdfbox.pdmodel.PDPage;

import java.io.IOException;
import java.util.List;

/**
 * Scans a page's content stream to determine whether it contains significant
 * vector graphics (diagrams, charts, figures) beyond plain text and simple
 * table borders.
 *
 * Three independent signals are checked:
 *  - Bezier curves (c/v/y operators): indicate arrows, rounded shapes, etc.
 *  - Fill operations (f/B/etc.): filled nodes, shaded boxes — rare in plain tables.
 *  - High subpath count (m/re > 30): dense line-based diagrams (graphs, flowcharts).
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
        return hasCurves || fillCount > 2 || subpathCount > 30;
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
