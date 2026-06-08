package com.saveyourtokens.model;

import com.saveyourtokens.model.element.DocumentElement;

import java.util.ArrayList;
import java.util.List;

/**
 * Mutable intermediate representation of a document, built progressively
 * by the pipeline stages. Each stage may add, remove, or replace elements.
 * Not thread-safe — owned by a single worker thread per conversion job.
 */
public class DocumentStructure {

    private final List<DocumentElement> elements = new ArrayList<>();

    public void add(DocumentElement element) {
        elements.add(element);
    }

    public void addAll(List<? extends DocumentElement> more) {
        elements.addAll(more);
    }

    public void remove(DocumentElement element) {
        elements.remove(element);
    }

    public List<DocumentElement> getElements() {
        return elements;
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }
}
