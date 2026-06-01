package com.gracefulsoul.directives.directives;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import com.gracefulsoul.directives.annotations.Directive;
import com.gracefulsoul.directives.core.DirectiveContext;
import com.gracefulsoul.directives.core.SemanticDirective;

/**
 * 검증 지시사항
 * 콘텐츠의 유효성 검증
 */
@Slf4j
@Directive(
        name = "validation",
        description = "콘텐츠 유효성 검증",
        priority = 100
)
public class ValidationDirective implements SemanticDirective {
    private static final String CONTENT = "content";
    private static final String RULES = "rules";

    @Override
    public String getName() {
        return "validation";
    }

    @Override
    public Object execute(DirectiveContext context, Map<String, Object> parameters) {
        String content = (String) parameters.get(CONTENT);
        String rules = (String) parameters.getOrDefault(RULES, "basic");

        log.info("Validating content with rules: {} in context: {}", rules, context.getContextId());

        Map<String, Object> validationResult = new HashMap<>();
        validationResult.put("valid", true);
        validationResult.put("errors", Map.of());
        validationResult.put("warnings", Map.of());

        switch (rules) {
            case "strict" -> performStrictValidation(content, validationResult);
            case "medium" -> performMediumValidation(content, validationResult);
            default -> performBasicValidation(content, validationResult);
        }

        return validationResult;
    }

    private void performBasicValidation(String content, Map<String, Object> result) {
        if (content == null || content.trim().isEmpty()) {
            result.put("valid", false);
            result.put("errors", Map.of("content", "Content cannot be empty"));
        }
    }

    private void performMediumValidation(String content, Map<String, Object> result) {
        performBasicValidation(content, result);
        if (content != null && content.length() < 10) {
            result.put("warnings", Map.of("content", "Content is very short"));
        }
    }

    private void performStrictValidation(String content, Map<String, Object> result) {
        performMediumValidation(content, result);
        if (content != null && !content.matches(".*[가-힣a-zA-Z0-9].*")) {
            result.put("valid", false);
            result.put("errors", Map.of("content", "Content must contain valid characters"));
        }
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public int getPriority() {
        return 100;
    }

    @Override
    public Map<String, String> getMetadata() {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("category", "validation");
        metadata.put("version", "1.0");
        return metadata;
    }
}
