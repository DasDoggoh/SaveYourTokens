package com.saveyourtokens.util;

public final class FileUtil {

    private FileUtil() {}

    /**
     * Replaces the file extension of {@code filename} with {@code newExtension}.
     * If the filename has no extension the new extension is simply appended.
     */
    public static String replaceExtension(String filename, String newExtension) {
        int dot = filename.lastIndexOf('.');
        String base = dot > 0 ? filename.substring(0, dot) : filename;
        return base + newExtension;
    }

    /**
     * Strips characters that are invalid in most file systems, replacing them with underscores.
     */
    public static String sanitizeFilename(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
