package com.saveyourtokens.conversion.markdown;

import com.saveyourtokens.model.element.ImageElement;

import java.nio.file.Path;

public final class ImageRenderer {

    private ImageRenderer() {}

    /**
     * Renders an image as a Markdown image reference using a path relative to the
     * output .md file's parent directory. Forward slashes are used for portability.
     */
    public static String render(ImageElement image, Path outputDir) {
        if (image.savedImagePath() == null) return "";
        String relative = outputDir.relativize(image.savedImagePath())
                .toString()
                .replace('\\', '/');
        return "![" + image.altText() + "](" + relative + ")";
    }
}
