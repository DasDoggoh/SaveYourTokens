package com.saveyourtokens.model.element;

import java.util.List;

/**
 * A detected table. The first row is treated as a header when {@code hasHeader} is true.
 * Cell text has been stripped of leading/trailing whitespace and internal newlines.
 */
public record TableElement(
        int pageNumber,
        double yPosition,
        List<List<String>> rows,
        boolean hasHeader
) implements DocumentElement {}
