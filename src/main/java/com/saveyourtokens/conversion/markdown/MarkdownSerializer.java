package com.saveyourtokens.conversion.markdown;

import com.saveyourtokens.model.DocumentStructure;
import com.saveyourtokens.model.element.*;

import java.nio.file.Path;

/**
 * Walks a {@link DocumentStructure} and dispatches each element to the appropriate
 * typed renderer, producing a complete Markdown string.
 */
public class MarkdownSerializer {

    private final Path outputDir;

    public MarkdownSerializer(Path outputDir) {
        this.outputDir = outputDir;
    }

    public String serialize(DocumentStructure structure) {
        StringBuilder sb = new StringBuilder();

        for (DocumentElement el : structure.getElements()) {
            String block = switch (el) {
                case HeadingElement h ->
                    "#".repeat(h.level()) + " " + h.text();

                case ParagraphElement p ->
                    SpanRenderer.render(p.spans());

                case TableElement t ->
                    TableRenderer.render(t);

                case ImageElement img ->
                    ImageRenderer.render(img, outputDir);

                case CodeBlockElement code ->
                    "```\n" + code.content() + "\n```";

                case HorizontalRuleElement ignored ->
                    "---";

                case OcrTextElement ocr ->
                    ocr.text();
            };

            if (block != null && !block.isBlank()) {
                sb.append(block).append("\n\n");
            }
        }

        // Normalise: trim trailing whitespace, ensure single trailing newline
        String result = sb.toString().stripTrailing();
        return result.isEmpty() ? "" : result + "\n";
    }
}
