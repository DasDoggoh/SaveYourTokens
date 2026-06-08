package com.saveyourtokens.conversion.stage;

import com.saveyourtokens.conversion.markdown.HeadingLevelMapper;
import com.saveyourtokens.model.ConversionJob;
import com.saveyourtokens.model.DocumentStructure;
import com.saveyourtokens.model.element.*;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Final pipeline stage. Performs three operations:
 * <ol>
 *   <li>Sorts all elements by (pageNumber, yPosition) to restore reading order.</li>
 *   <li>Builds a font-size histogram across all paragraphs and uses it to determine
 *       which font sizes correspond to headings (H1, H2, H3).</li>
 *   <li>Promotes ParagraphElements whose dominant font size clears the heading threshold
 *       to HeadingElements, replacing them in the structure.</li>
 * </ol>
 */
public class StructureAssemblerStage implements PipelineStage {

    @Override
    public DocumentStructure process(PDDocument doc, DocumentStructure structure, ConversionJob job) {
        List<DocumentElement> sorted = new ArrayList<>(structure.getElements());
        sorted.sort(Comparator.comparingInt(DocumentElement::pageNumber)
                .thenComparingDouble(DocumentElement::yPosition));

        List<Float> allFontSizes = sorted.stream()
                .filter(el -> el instanceof ParagraphElement)
                .map(el -> ((ParagraphElement) el).dominantFontSize())
                .toList();

        HeadingLevelMapper mapper = new HeadingLevelMapper(allFontSizes);

        DocumentStructure result = new DocumentStructure();
        for (DocumentElement el : sorted) {
            if (el instanceof ParagraphElement p) {
                int level = mapper.headingLevel(p.dominantFontSize());
                if (level > 0) {
                    String text = p.spans().stream()
                            .map(TextSpan::text)
                            .reduce("", String::concat)
                            .strip();
                    if (!text.isBlank()) {
                        result.add(new HeadingElement(p.pageNumber(), p.yPosition(), level, text));
                        continue;
                    }
                }
            }
            result.add(el);
        }

        return result;
    }
}
