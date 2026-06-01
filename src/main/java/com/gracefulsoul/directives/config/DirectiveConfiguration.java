package com.gracefulsoul.directives.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.gracefulsoul.directives.core.DirectiveRegistry;
import com.gracefulsoul.directives.directives.*;

/**
 * 지시사항 설정
 */
@Configuration
public class DirectiveConfiguration {

    /**
     * 지시사항 등록
     */
    @Bean
    public DirectiveRegistry directiveRegistry() {
        DirectiveRegistry registry = new DirectiveRegistry();

        // 지시사항 등록
        registry.register(new ValidationDirective());
        registry.register(new AccessControlDirective());
        registry.register(new ContentFormattingDirective());
        registry.register(new CachingDirective());

        return registry;
    }

    /**
     * 유효성 검증 지시사항
     */
    @Bean
    public ValidationDirective validationDirective() {
        return new ValidationDirective();
    }

    /**
     * 접근 제어 지시사항
     */
    @Bean
    public AccessControlDirective accessControlDirective() {
        return new AccessControlDirective();
    }

    /**
     * 콘텐츠 형식 지정 지시사항
     */
    @Bean
    public ContentFormattingDirective contentFormattingDirective() {
        return new ContentFormattingDirective();
    }

    /**
     * 캐싱 지시사항
     */
    @Bean
    public CachingDirective cachingDirective() {
        return new CachingDirective();
    }
}
