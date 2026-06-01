package com.gracefulsoul.directives.core;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 지시사항 실행 컨텍스트
 * 런타임 환경 정보를 포함
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectiveContext {
    /**
     * 컨텍스트 ID
     */
    private String contextId;

    /**
     * 현재 사용자 ID
     */
    private String userId;

    /**
     * 요청 소스 타입
     */
    private String sourceType;

    /**
     * 컨텍스트 메타데이터
     */
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();

    /**
     * 확장 데이터
     */
    @Builder.Default
    private Map<String, Object> attributes = new HashMap<>();

    /**
     * 컨텍스트에 속성 추가
     */
    public void setAttribute(String key, Object value) {
        this.attributes.put(key, value);
    }

    /**
     * 컨텍스트에서 속성 조회
     */
    public Object getAttribute(String key) {
        return this.attributes.get(key);
    }

    /**
     * 메타데이터에 항목 추가
     */
    public void addMetadata(String key, Object value) {
        this.metadata.put(key, value);
    }

    /**
     * 메타데이터 조회
     */
    public Object getMetadata(String key) {
        return this.metadata.get(key);
    }
}
