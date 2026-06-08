package com.saveyourtokens.conversion.stage;

import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.DocumentStructure;
import com.saveyourtokens.model.element.ParagraphElement;
import com.saveyourtokens.model.element.TableElement;
import org.apache.pdfbox.pdmodel.PDDocument;
import technology.tabula.*;
import technology.tabula.extractors.BasicExtractionAlgorithm;
import technology.tabula.extractors.SpreadsheetExtractionAlgorithm;

import java.util.ArrayList;
import java.util.List;

/**
 * Detects tables in the PDF using Tabula's two extraction algorithms:
 * <ul>
 *   <li>SpreadsheetExtractionAlgorithm — for tables with visible ruling lines.</li>
 *   <li>BasicExtractionAlgorithm — for borderless tables aligned by whitespace.</li>
 * </ul>
 * For each detected table, the overlapping ParagraphElements already in the structure
 * are removed to avoid duplicate content, and a TableElement is inserted in their place.
 */
public class TableExtractionStage implements PipelineStage {

    private static final SpreadsheetExtractionAlgorithm SPREADSHEET_ALGO =
            new SpreadsheetExtractionAlgorithm();
    private static final BasicExtractionAlgorithm BASIC_ALGO =
            new BasicExtractionAlgorithm();

    @Override
    public DocumentStructure process(PDDocument doc, DocumentStructure structure, ConversionJob job)
            throws Exception {
        try (ObjectExtractor extractor = new ObjectExtractor(doc)) {
            PageIterator pages = extractor.extract();
            int pageNumber = 0;

            while (pages.hasNext()) {
                if (job.isCancelled()) break;
                Page page = pages.next();
                pageNumber++;

                List<Table> tables = extractTables(page);
                for (Table table : tables) {
                    if (table.getRows().isEmpty()) continue;

                    List<List<String>> rows = toStringRows(table);
                    if (rows.isEmpty()) continue;

                    boolean hasHeader = rows.size() > 1;
                    double tableTop = table.getTop();
                    double tableBottom = tableTop + table.getHeight();
                    int finalPage = pageNumber;

                    // Remove paragraph text that falls within the table bounding box.
                    structure.getElements().removeIf(el ->
                            el instanceof ParagraphElement p
                            && p.pageNumber() == finalPage
                            && p.yPosition() >= tableTop - 5
                            && p.yPosition() <= tableBottom + 5);

                    structure.add(new TableElement(pageNumber, tableTop, rows, hasHeader));
                }
            }
        }
        return structure;
    }

    private List<Table> extractTables(Page page) {
        List<Table> tables = new ArrayList<>();
        if (SPREADSHEET_ALGO.isTabular(page)) {
            tables.addAll(SPREADSHEET_ALGO.extract(page));
        }
        if (tables.isEmpty()) {
            tables.addAll(BASIC_ALGO.extract(page));
        }
        return tables;
    }

    private List<List<String>> toStringRows(Table table) {
        List<List<String>> rows = new ArrayList<>();
        for (List<RectangularTextContainer> row : table.getRows()) {
            List<String> cells = new ArrayList<>();
            for (RectangularTextContainer cell : row) {
                cells.add(cell.getText().replace("\n", " ").strip());
            }
            rows.add(cells);
        }
        return rows;
    }
}
