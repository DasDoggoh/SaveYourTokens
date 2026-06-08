package com.saveyourtokens.io;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import java.io.IOException;
import java.nio.file.Path;

public final class PdfLoader {

    private PdfLoader() {}

    /**
     * Opens a PDDocument from disk.
     *
     * @throws InvalidPasswordException if the PDF is password-protected
     * @throws IOException              if the file is unreadable or not a valid PDF
     */
    public static PDDocument open(Path pdfPath) throws IOException {
        return PDDocument.load(pdfPath.toFile());
    }
}
