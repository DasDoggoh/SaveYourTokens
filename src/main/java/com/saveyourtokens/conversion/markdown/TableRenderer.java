package com.saveyourtokens.conversion.markdown;

import com.saveyourtokens.model.element.TableElement;

import java.util.List;

public final class TableRenderer {

    private TableRenderer() {}

    /**
     * Renders a table as a GitHub Flavored Markdown pipe table.
     * The first row is always treated as the header row (required by GFM spec).
     */
    public static String render(TableElement table) {
        List<List<String>> rows = table.rows();
        if (rows.isEmpty()) return "";

        int numCols = rows.stream().mapToInt(List::size).max().orElse(0);
        if (numCols == 0) return "";

        int[] colWidths = computeColWidths(rows, numCols);
        StringBuilder sb = new StringBuilder();

        sb.append(renderRow(rows.get(0), colWidths, numCols));
        sb.append(renderSeparator(colWidths, numCols));

        for (int i = 1; i < rows.size(); i++) {
            sb.append(renderRow(rows.get(i), colWidths, numCols));
        }

        return sb.toString().stripTrailing();
    }

    private static int[] computeColWidths(List<List<String>> rows, int numCols) {
        int[] widths = new int[numCols];
        for (List<String> row : rows) {
            for (int i = 0; i < row.size() && i < numCols; i++) {
                widths[i] = Math.max(widths[i], row.get(i).length());
            }
        }
        for (int i = 0; i < numCols; i++) {
            widths[i] = Math.max(3, widths[i]); // GFM minimum is 3 dashes
        }
        return widths;
    }

    private static String renderRow(List<String> row, int[] colWidths, int numCols) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < numCols; i++) {
            String cell = i < row.size() ? sanitize(row.get(i)) : "";
            sb.append(' ').append(padRight(cell, colWidths[i])).append(" |");
        }
        return sb.append('\n').toString();
    }

    private static String renderSeparator(int[] colWidths, int numCols) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < numCols; i++) {
            sb.append(' ').append("-".repeat(colWidths[i])).append(" |");
        }
        return sb.append('\n').toString();
    }

    private static String sanitize(String cell) {
        return cell.replace("|", "\\|").replace("\n", " ");
    }

    private static String padRight(String s, int width) {
        if (s.length() >= width) return s;
        return s + " ".repeat(width - s.length());
    }
}
