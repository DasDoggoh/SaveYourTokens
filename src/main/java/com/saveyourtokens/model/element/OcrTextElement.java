package com.saveyourtokens.model.element;

/** Text recovered via OCR for a scanned page that contained no extractable text. */
public record OcrTextElement(int pageNumber, double yPosition, String text)
        implements DocumentElement {}
