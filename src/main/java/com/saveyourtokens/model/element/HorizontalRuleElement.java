package com.saveyourtokens.model.element;

/** A horizontal rule, typically inferred from a full-width ruling line in the PDF. */
public record HorizontalRuleElement(int pageNumber, double yPosition)
        implements DocumentElement {}
