package com.gracefulsoul.directives.core;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 메타지침 등록소
 * 모든 지시사항을 관리하는 중앙 레지스트리
 */
@Slf4j
@Component
public class DirectiveRegistry {
    private final Map<String, SemanticDirective> directives = new ConcurrentHashMap<>();

    /**
     * 지시사항 등록
     */
    public void register(SemanticDirective directive) {
        if (!directive.isValid()) {
            log.warn("Invalid directive: {}", directive.getName());
            return;
        }
        directives.put(directive.getName(), directive);
        log.info("Directive registered: {} (priority: {})",
                directive.getName(), directive.getPriority());
    }

    /**
     * 지시사항 등록 취소
     */
    public void unregister(String directiveName) {
        directives.remove(directiveName);
        log.info("Directive unregistered: {}", directiveName);
    }

    /**
     * 이름으로 지시사항 조회
     */
    public Optional<SemanticDirective> getDirective(String name) {
        return Optional.ofNullable(directives.get(name));
    }

    /**
     * 우선순위 순서로 모든 지시사항 반환
     */
    public List<SemanticDirective> getDirectivesByPriority() {
        return directives.values().stream()
                .sorted(Comparator.comparingInt(SemanticDirective::getPriority).reversed())
                .collect(Collectors.toList());
    }

    /**
     * 등록된 지시사항 목록 반환
     */
    public Collection<SemanticDirective> getAllDirectives() {
        return directives.values();
    }

    /**
     * 지시사항 존재 여부 확인
     */
    public boolean contains(String name) {
        return directives.containsKey(name);
    }

    /**
     * 레지스트리 비우기
     */
    public void clear() {
        directives.clear();
    }

    /**
     * 등록된 지시사항 개수 반환
     */
    public int size() {
        return directives.size();
    }
}
