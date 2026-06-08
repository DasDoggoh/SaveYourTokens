package com.saveyourtokens.conversion.pdf;

import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDFontDescriptor;

public final class FontStyleAnalyzer {

    private FontStyleAnalyzer() {}

    /**
     * Infers bold from the font's PostScript name and its font descriptor flags.
     * This is a heuristic: non-standard font naming conventions may produce false negatives.
     */
    public static boolean isBold(PDFont font) {
        String name = fontName(font);
        if (containsAny(name, "bold", "heavy", "black", "extrabold", "demibold", "semibold")) {
            return true;
        }
        PDFontDescriptor desc = font.getFontDescriptor();
        return desc != null && desc.isForceBold();
    }

    /**
     * Infers italic from the font name and the italic angle in the font descriptor.
     * An italic angle outside [-0.5, 0.5] degrees indicates a slanted font.
     */
    public static boolean isItalic(PDFont font) {
        String name = fontName(font);
        if (containsAny(name, "italic", "oblique", "slanted", "inclined")) {
            return true;
        }
        PDFontDescriptor desc = font.getFontDescriptor();
        if (desc == null) return false;
        return desc.isItalic() || Math.abs(desc.getItalicAngle()) > 0.5f;
    }

    private static String fontName(PDFont font) {
        String name = font.getName();
        return name != null ? name.toLowerCase() : "";
    }

    private static boolean containsAny(String name, String... tokens) {
        for (String token : tokens) {
            if (name.contains(token)) return true;
        }
        return false;
    }
}
