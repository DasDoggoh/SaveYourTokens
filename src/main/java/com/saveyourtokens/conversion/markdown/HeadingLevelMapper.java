package com.saveyourtokens.conversion.markdown;

import java.util.List;

/**
 * Determines Markdown heading levels from a document-wide font-size distribution.
 * The body font size is estimated as the median of all observed sizes. Paragraphs
 * with a dominant size significantly above the median are promoted to headings.
 *
 * <p>Thresholds (relative to body size):
 * <ul>
 *   <li>H1 — ≥ 1.8×</li>
 *   <li>H2 — ≥ 1.35×</li>
 *   <li>H3 — ≥ 1.15×</li>
 * </ul>
 */
public class HeadingLevelMapper {

    private final float h1Threshold;
    private final float h2Threshold;
    private final float h3Threshold;

    public HeadingLevelMapper(List<Float> allFontSizes) {
        float bodySize = estimateBodySize(allFontSizes);
        h1Threshold = bodySize * 1.80f;
        h2Threshold = bodySize * 1.35f;
        h3Threshold = bodySize * 1.15f;
    }

    /**
     * @return heading level 1–3, or 0 if the font size represents body text.
     */
    public int headingLevel(float fontSize) {
        if (fontSize >= h1Threshold) return 1;
        if (fontSize >= h2Threshold) return 2;
        if (fontSize >= h3Threshold) return 3;
        return 0;
    }

    private float estimateBodySize(List<Float> sizes) {
        if (sizes == null || sizes.isEmpty()) return 12f;
        List<Float> sorted = sizes.stream().sorted().toList();
        return sorted.get(sorted.size() / 2); // median
    }
}
