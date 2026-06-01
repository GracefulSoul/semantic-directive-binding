package com.gracefulsoul.directives.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 메타지침 프로세서
 * 지시사항 실행을 관리하고 결과를 처리
 */
@Slf4j
@Component
public class DirectiveProcessor {
    private final DirectiveRegistry registry;

    public DirectiveProcessor(DirectiveRegistry registry) {
        this.registry = registry;
    }

    /**
     * 단일 지시사항 실행
     */
    public Object execute(String directiveName, DirectiveContext context, Map<String, Object> parameters) {
        return registry.getDirective(directiveName)
                .map(directive -> {
                    try {
                        log.debug("Executing directive: {} with context: {}", directiveName, context.getContextId());
                        return directive.execute(context, parameters);
                    } catch (Exception e) {
                        log.error("Error executing directive: {}", directiveName, e);
                        return null;
                    }
                })
                .orElseThrow(() -> new IllegalArgumentException("Directive not found: " + directiveName));
    }

    /**
     * 다중 지시사항 순차 실행
     */
    public Map<String, Object> executeSequence(List<String> directiveNames,
                                                DirectiveContext context,
                                                Map<String, Object> parameters) {
        Map<String, Object> results = new HashMap<>();

        for (String directiveName : directiveNames) {
            try {
                Object result = execute(directiveName, context, parameters);
                results.put(directiveName, result);
                log.debug("Directive executed successfully: {}", directiveName);
            } catch (Exception e) {
                log.error("Failed to execute directive: {}", directiveName, e);
                results.put(directiveName, Map.of("error", e.getMessage()));
            }
        }

        return results;
    }

    /**
     * 우선순위 순서로 모든 지시사항 실행
     */
    public Map<String, Object> executeAll(DirectiveContext context, Map<String, Object> parameters) {
        Map<String, Object> results = new HashMap<>();
        List<SemanticDirective> directives = registry.getDirectivesByPriority();

        for (SemanticDirective directive : directives) {
            try {
                Object result = directive.execute(context, parameters);
                results.put(directive.getName(), result);
                log.debug("All directive executed: {}", directive.getName());
            } catch (Exception e) {
                log.error("Error executing directive: {}", directive.getName(), e);
                results.put(directive.getName(), Map.of("error", e.getMessage()));
            }
        }

        return results;
    }

    /**
     * 특정 조건에 맞는 지시사항 실행
     */
    public Map<String, Object> executeWithPredicate(DirectiveContext context,
                                                     Map<String, Object> parameters,
                                                     java.util.function.Predicate<SemanticDirective> predicate) {
        Map<String, Object> results = new HashMap<>();

        registry.getAllDirectives().stream()
                .filter(predicate)
                .sorted(java.util.Comparator.comparingInt(SemanticDirective::getPriority).reversed())
                .forEach(directive -> {
                    try {
                        Object result = directive.execute(context, parameters);
                        results.put(directive.getName(), result);
                    } catch (Exception e) {
                        log.error("Error executing directive: {}", directive.getName(), e);
                        results.put(directive.getName(), Map.of("error", e.getMessage()));
                    }
                });

        return results;
    }
}
