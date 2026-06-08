package com.saveyourtokens.model.element;

/** A Markdown heading of the given level (1–6). Produced by StructureAssemblerStage. */
public record HeadingElement(int pageNumber, double yPosition, int level, String text)
        implements DocumentElement {}
