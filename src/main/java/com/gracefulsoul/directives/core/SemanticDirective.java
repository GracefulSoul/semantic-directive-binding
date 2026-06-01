package com.gracefulsoul.directives.core;

import java.util.Map;

/**
 * 메타지침의 기본 인터페이스
 * 의미론적으로 바인딩된 지시사항을 표현
 */
public interface SemanticDirective {
    /**
     * 지시사항의 이름 반환
     */
    String getName();

    /**
     * 지시사항 실행
     * @param context 실행 컨텍스트
     * @param parameters 매개변수
     * @return 실행 결과
     */
    Object execute(DirectiveContext context, Map<String, Object> parameters);

    /**
     * 지시사항이 유효한지 검증
     */
    boolean isValid();

    /**
     * 지시사항의 우선순위 반환 (높을수록 먼저 실행)
     */
    int getPriority();

    /**
     * 지시사항의 메타데이터 반환
     */
    Map<String, String> getMetadata();
}
