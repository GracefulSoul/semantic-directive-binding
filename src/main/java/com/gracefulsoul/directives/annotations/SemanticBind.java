package com.gracefulsoul.directives.annotations;

import java.lang.annotation.*;

/**
 * 의미론적 바인딩 어노테이션
 * 메서드나 필드에 지시사항을 바인딩
 */
@Target({ElementType.METHOD, ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SemanticBind {
    /**
     * 바인딩할 지시사항 이름
     */
    String directive();

    /**
     * 바인딩 타입
     */
    BindingType type() default BindingType.AUTOMATIC;

    /**
     * 필수 여부
     */
    boolean required() default false;

    /**
     * 메타데이터 키-값 쌍
     */
    String[] metadata() default {};

    enum BindingType {
        /**
         * 자동 바인딩
         */
        AUTOMATIC,
        /**
         * 수동 바인딩
         */
        MANUAL,
        /**
         * 조건부 바인딩
         */
        CONDITIONAL
    }
}
