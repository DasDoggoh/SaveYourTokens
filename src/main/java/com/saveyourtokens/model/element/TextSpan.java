package com.saveyourtokens.model.element;

/** A contiguous run of text sharing the same bold/italic attributes. */
public record TextSpan(String text, boolean bold, boolean italic) {}
