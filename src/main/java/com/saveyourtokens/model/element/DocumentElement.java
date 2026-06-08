package com.saveyourtokens.model.element;

/**
 * Sealed base type for all document elements in the intermediate representation.
 * The {@code pageNumber} and {@code yPosition} fields drive the sort order applied
 * by StructureAssemblerStage to reconstruct reading order.
 */
public sealed interface DocumentElement
        permits HeadingElement, ParagraphElement, TableElement,
                ImageElement, CodeBlockElement, HorizontalRuleElement, OcrTextElement {

    int pageNumber();
    double yPosition();
}
