package com.gracefulsoul.directives;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * 메타지침 바인딩 샘플 애플리케이션
 */
@SpringBootApplication
@EnableAspectJAutoProxy
public class SemanticDirectiveBindingApplication {

    public static void main(String[] args) {
        SpringApplication.run(SemanticDirectiveBindingApplication.class, args);
    }
}
