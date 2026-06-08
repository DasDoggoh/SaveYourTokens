package com.saveyourtokens.conversion.pdf;

/**
 * Checks at class-load time whether the Tesseract binary is present on the system PATH.
 * The result is cached for the lifetime of the JVM.
 */
public final class OcrAvailability {

    private static final boolean AVAILABLE;

    static {
        boolean available = false;
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"tesseract", "--version"});
            available = process.waitFor() == 0;
        } catch (Exception ignored) {
        }
        AVAILABLE = available;
    }

    private OcrAvailability() {}

    public static boolean isAvailable() {
        return AVAILABLE;
    }
}
