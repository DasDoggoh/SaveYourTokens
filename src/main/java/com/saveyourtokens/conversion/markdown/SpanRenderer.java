package com.saveyourtokens.conversion.markdown;

import com.saveyourtokens.model.element.TextSpan;

import java.util.List;

public final class SpanRenderer {

    private SpanRenderer() {}

    /**
     * Renders a list of styled text spans to an inline Markdown string.
     * Font colors are intentionally omitted — they add HTML noise that most
     * LLM interfaces strip and do not render.
     */
    public static String render(List<TextSpan> spans) {
        StringBuilder sb = new StringBuilder();
        for (TextSpan span : spans) {
            String text = span.text();
            if (span.bold() && span.italic()) {
                sb.append("***").append(text).append("***");
            } else if (span.bold()) {
                sb.append("**").append(text).append("**");
            } else if (span.italic()) {
                sb.append("*").append(text).append("*");
            } else {
                sb.append(text);
            }
        }
        return sb.toString();
    }
}
