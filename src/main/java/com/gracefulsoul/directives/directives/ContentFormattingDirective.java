package com.gracefulsoul.directives.directives;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import com.gracefulsoul.directives.annotations.Directive;
import com.gracefulsoul.directives.core.DirectiveContext;
import com.gracefulsoul.directives.core.SemanticDirective;

/**
 * 콘텐츠 형식 지정 지시사항
 * 문서의 형식을 변환
 */
@Slf4j
@Directive(
        name = "content-formatting",
        description = "콘텐츠 형식 지정 및 변환",
        priority = 80
)
public class ContentFormattingDirective implements SemanticDirective {
    private static final String FORMAT_TYPE = "formatType";
    private static final String CONTENT = "content";

    @Override
    public String getName() {
        return "content-formatting";
    }

    @Override
    public Object execute(DirectiveContext context, Map<String, Object> parameters) {
        String content = (String) parameters.get(CONTENT);
        String formatType = (String) parameters.getOrDefault(FORMAT_TYPE, "markdown");

        log.info("Formatting content with type: {} by user: {}", formatType, context.getUserId());

        return switch (formatType) {
            case "html" -> formatAsHtml(content);
            case "plain" -> formatAsPlain(content);
            default -> formatAsMarkdown(content);
        };
    }

    private String formatAsHtml(String content) {
        return "<p>" + content.replace("\n", "</p><p>") + "</p>";
    }

    private String formatAsMarkdown(String content) {
        return "# Content\n\n" + content;
    }

    private String formatAsPlain(String content) {
        return content.strip();
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public int getPriority() {
        return 80;
    }

    @Override
    public Map<String, String> getMetadata() {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("category", "formatting");
        metadata.put("version", "1.0");
        return metadata;
    }
}
