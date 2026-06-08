package com.saveyourtokens.io;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ImageExporter {

    private ImageExporter() {}

    /**
     * Saves {@code image} as a PNG inside an {@code images/} subdirectory of {@code outputDir}.
     *
     * @param baseName file name without extension (e.g. "report-img-1")
     * @return the absolute path of the saved PNG
     */
    public static Path save(BufferedImage image, Path outputDir, String baseName) throws IOException {
        Path imagesDir = outputDir.resolve("images");
        Files.createDirectories(imagesDir);
        Path target = imagesDir.resolve(baseName + ".png");
        if (!ImageIO.write(image, "PNG", target.toFile())) {
            throw new IOException("No suitable PNG writer found for image: " + baseName);
        }
        return target;
    }
}
