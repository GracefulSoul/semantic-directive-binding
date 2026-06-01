package com.gracefulsoul.directives.annotations;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 메타지침 정의 어노테이션
 * 클래스가 SemanticDirective를 구현함을 표시
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Directive {
    /**
     * 지시사항 이름
     */
    String name();

    /**
     * 지시사항 설명
     */
    String description() default "";

    /**
     * 실행 우선순위 (높을수록 먼저 실행)
     */
    int priority() default 0;

    /**
     * 지시사항 활성화 여부
     */
    boolean enabled() default true;
}
