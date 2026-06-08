package com.saveyourtokens.conversion.pdf;

import java.util.concurrent.TimeUnit;

/**
 * Checks at class-load time whether the Tesseract binary is present on the system PATH.
 * The result is cached for the lifetime of the JVM. The check times out after 5 seconds
 * so it never blocks startup on systems where Tesseract is not installed.
 */
public final class OcrAvailability {

    private static final boolean AVAILABLE;

    static {
        boolean available = false;
        try {
            Process process = Runtime.getRuntime().exec(new String[]{"tesseract", "--version"});
            // waitFor with a timeout prevents hanging if Tesseract blocks on stdin
            boolean finished = process.waitFor(5, TimeUnit.SECONDS);
            available = finished && process.exitValue() == 0;
            if (!finished) process.destroyForcibly();
        } catch (Exception ignored) {
        }
        AVAILABLE = available;
    }

    private OcrAvailability() {}

    public static boolean isAvailable() {
        return AVAILABLE;
    }
}
