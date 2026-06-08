package com.saveyourtokens.model.element;

import java.util.List;

/**
 * A block of body text composed of styled spans.
 * {@code dominantFontSize} is the most-frequent font size in the paragraph,
 * used by StructureAssemblerStage to decide whether to promote it to a heading.
 */
public record ParagraphElement(
        int pageNumber,
        double yPosition,
        List<TextSpan> spans,
        float dominantFontSize
) implements DocumentElement {}
