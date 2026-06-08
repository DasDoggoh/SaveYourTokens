package com.saveyourtokens.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class MarkdownWriter {

    private MarkdownWriter() {}

    /**
     * Atomically writes {@code content} to {@code targetPath} by writing to a temp
     * file first and then renaming it, preventing half-written output on failure.
     */
    public static void write(String content, Path targetPath) throws IOException {
        Files.createDirectories(targetPath.getParent());
        Path tmp = Files.createTempFile(targetPath.getParent(), ".syt-", ".tmp");
        try {
            Files.writeString(tmp, content, StandardCharsets.UTF_8);
            try {
                Files.move(tmp, targetPath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                // FAT32, network drives, and some Windows configurations do not support
                // atomic moves across allocation units — fall back to a plain replace.
                Files.move(tmp, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            Files.deleteIfExists(tmp);
            throw e;
        }
    }
}
