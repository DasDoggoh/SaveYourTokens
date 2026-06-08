package com.saveyourtokens.model;

import java.time.Duration;
import java.util.List;

/**
 * Immutable result of a completed conversion. {@code warnings} contains
 * non-fatal issues encountered (e.g. encrypted embedded images skipped).
 */
public record ConversionResult(
        ConversionJob job,
        String markdownContent,
        List<String> warnings,
        Duration elapsed
) {}
