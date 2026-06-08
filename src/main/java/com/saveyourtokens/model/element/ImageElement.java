package com.saveyourtokens.model.element;

import java.nio.file.Path;

/** An extracted image saved to disk alongside the output .md file. */
public record ImageElement(
        int pageNumber,
        double yPosition,
        Path savedImagePath,
        String altText
) implements DocumentElement {}
