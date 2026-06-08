package com.saveyourtokens.model.element;

/** A verbatim code block detected from a monospaced font region. */
public record CodeBlockElement(int pageNumber, double yPosition, String content)
        implements DocumentElement {}
