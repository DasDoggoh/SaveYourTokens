package com.saveyourtokens.conversion.pdf;

import com.saveyourtokens.model.DocumentStructure;
import com.saveyourtokens.model.element.ParagraphElement;
import com.saveyourtokens.model.element.TextSpan;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.*;

/**
 * Extends PDFTextStripper to capture per-character font attributes (bold, italic,
 * font size) and group them into {@link ParagraphElement} instances added to the
 * provided {@link DocumentStructure}.
 *
 * <p>Algorithm overview per page:
 * <ol>
 *   <li>Accumulate {@link PositionedChar} objects from each {@code writeString} call.</li>
 *   <li>On {@code endPage}, group chars into lines by y-coordinate proximity.</li>
 *   <li>Group lines into paragraphs by vertical gap (gap &gt; 1.8× avg font size = new paragraph).</li>
 *   <li>Collapse adjacent same-style runs into {@link TextSpan} lists.</li>
 * </ol>
 */
public class FormattingAwarePDFStripper extends PDFTextStripper {

    private static final float LINE_Y_THRESHOLD = 2.5f;

    private final DocumentStructure structure;
    private final List<PositionedChar> pageChars = new ArrayList<>();
    private int pageIndex = 0;

    private record PositionedChar(String text, float x, float y, float fontSize, boolean bold, boolean italic) {}

    public FormattingAwarePDFStripper(DocumentStructure structure) throws IOException {
        super();
        setSortByPosition(true);
        this.structure = structure;
    }

    @Override
    protected void startPage(PDPage page) throws IOException {
        pageChars.clear();
        pageIndex++;
        super.startPage(page);
    }

    @Override
    protected void endPage(PDPage page) throws IOException {
        buildElementsFromPageChars();
        super.endPage(page);
    }

    @Override
    protected void writeString(String text, List<TextPosition> textPositions) throws IOException {
        if (textPositions == null) return;

        for (TextPosition tp : textPositions) {
            if (tp.getFont() == null) continue;
            String ch = tp.getUnicode();
            if (ch == null || ch.isEmpty()) continue;

            float fontSize = tp.getFontSizeInPt();
            if (fontSize <= 0) fontSize = 12f;

            boolean bold = FontStyleAnalyzer.isBold(tp.getFont());
            boolean italic = FontStyleAnalyzer.isItalic(tp.getFont());

            pageChars.add(new PositionedChar(ch, tp.getX(), tp.getY(), fontSize, bold, italic));
        }
    }

    private void buildElementsFromPageChars() {
        if (pageChars.isEmpty()) return;

        List<List<PositionedChar>> lines = groupIntoLines(pageChars);
        List<List<List<PositionedChar>>> paragraphs = groupIntoParagraphs(lines);

        for (List<List<PositionedChar>> paragraph : paragraphs) {
            if (paragraph.isEmpty()) continue;

            PositionedChar firstChar = paragraph.get(0).get(0);
            double yPos = firstChar.y();
            float dominantFontSize = computeDominantFontSize(paragraph);
            List<TextSpan> spans = buildSpans(paragraph);

            if (!spans.isEmpty() && !isAllWhitespace(spans)) {
                structure.add(new ParagraphElement(pageIndex, yPos, List.copyOf(spans), dominantFontSize));
            }
        }
    }

    private List<List<PositionedChar>> groupIntoLines(List<PositionedChar> chars) {
        List<List<PositionedChar>> lines = new ArrayList<>();
        List<PositionedChar> current = new ArrayList<>();
        float lastY = chars.get(0).y();

        for (PositionedChar pc : chars) {
            if (Math.abs(pc.y() - lastY) > LINE_Y_THRESHOLD && !current.isEmpty()) {
                lines.add(new ArrayList<>(current));
                current.clear();
                lastY = pc.y();
            }
            current.add(pc);
        }
        if (!current.isEmpty()) lines.add(current);
        return lines;
    }

    private List<List<List<PositionedChar>>> groupIntoParagraphs(List<List<PositionedChar>> lines) {
        if (lines.isEmpty()) return List.of();

        List<List<List<PositionedChar>>> paragraphs = new ArrayList<>();
        List<List<PositionedChar>> current = new ArrayList<>();
        current.add(lines.get(0));

        for (int i = 1; i < lines.size(); i++) {
            List<PositionedChar> prevLine = lines.get(i - 1);
            List<PositionedChar> currLine = lines.get(i);

            float gap = Math.abs(currLine.get(0).y() - prevLine.get(0).y());
            float avgSize = avgFontSize(currLine);

            if (gap > avgSize * 1.8f) {
                paragraphs.add(new ArrayList<>(current));
                current = new ArrayList<>();
            }
            current.add(currLine);
        }
        if (!current.isEmpty()) paragraphs.add(current);
        return paragraphs;
    }

    private List<TextSpan> buildSpans(List<List<PositionedChar>> lines) {
        List<TextSpan> spans = new ArrayList<>();
        StringBuilder buffer = new StringBuilder();
        Boolean bold = null;
        boolean italic = false;

        for (int li = 0; li < lines.size(); li++) {
            List<PositionedChar> line = lines.get(li);
            for (PositionedChar pc : line) {
                if (bold == null) {
                    bold = pc.bold();
                    italic = pc.italic();
                }
                if (pc.bold() != bold || pc.italic() != italic) {
                    String t = buffer.toString().stripTrailing();
                    if (!t.isBlank()) spans.add(new TextSpan(t, bold, italic));
                    buffer.setLength(0);
                    bold = pc.bold();
                    italic = pc.italic();
                }
                buffer.append(pc.text());
            }
            if (li < lines.size() - 1) buffer.append(' ');
        }

        if (!buffer.isEmpty()) {
            String t = buffer.toString().strip();
            if (!t.isBlank() && bold != null) {
                spans.add(new TextSpan(t, bold, italic));
            }
        }

        return mergeAdjacent(spans);
    }

    private List<TextSpan> mergeAdjacent(List<TextSpan> spans) {
        if (spans.size() <= 1) return spans;
        List<TextSpan> merged = new ArrayList<>();
        TextSpan acc = spans.get(0);
        for (int i = 1; i < spans.size(); i++) {
            TextSpan s = spans.get(i);
            if (s.bold() == acc.bold() && s.italic() == acc.italic()) {
                acc = new TextSpan(acc.text() + s.text(), acc.bold(), acc.italic());
            } else {
                merged.add(acc);
                acc = s;
            }
        }
        merged.add(acc);
        return merged;
    }

    private float computeDominantFontSize(List<List<PositionedChar>> lines) {
        Map<Float, Integer> sizeWeights = new HashMap<>();
        for (List<PositionedChar> line : lines) {
            for (PositionedChar pc : line) {
                sizeWeights.merge(pc.fontSize(), 1, Integer::sum);
            }
        }
        return sizeWeights.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(12f);
    }

    private float avgFontSize(List<PositionedChar> line) {
        if (line.isEmpty()) return 12f;
        float sum = 0;
        for (PositionedChar pc : line) sum += pc.fontSize();
        return sum / line.size();
    }

    private boolean isAllWhitespace(List<TextSpan> spans) {
        return spans.stream().allMatch(s -> s.text().isBlank());
    }
}
