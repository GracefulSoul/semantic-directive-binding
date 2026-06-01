package com.gracefulsoul.directives;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.gracefulsoul.directives.core.DirectiveContext;
import com.gracefulsoul.directives.core.DirectiveProcessor;
import com.gracefulsoul.directives.core.DirectiveRegistry;
import com.gracefulsoul.directives.directives.ValidationDirective;
import com.gracefulsoul.directives.model.Document;
import com.gracefulsoul.directives.service.DocumentService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class SemanticDirectiveBindingApplicationTests {

    @Autowired
    private DirectiveRegistry directiveRegistry;

    @Autowired
    private DirectiveProcessor directiveProcessor;

    @Autowired
    private DocumentService documentService;

    @BeforeEach
    void setUp() {
        directiveRegistry.clear();
        directiveRegistry.register(new ValidationDirective());
    }

    @Test
    void contextLoads() {
        assertThat(directiveRegistry).isNotNull();
        assertThat(directiveProcessor).isNotNull();
    }

    @Test
    void testDirectiveRegistration() {
        assertThat(directiveRegistry.size()).isGreaterThan(0);
        assertThat(directiveRegistry.getDirective("validation")).isPresent();
    }

    @Test
    void testDirectiveExecution() {
        DirectiveContext context = DirectiveContext.builder()
                .contextId("test-context")
                .userId("testUser")
                .sourceType("test")
                .build();

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("content", "Test Content");
        parameters.put("rules", "basic");

        Object result = directiveProcessor.execute("validation", context, parameters);
        assertThat(result).isNotNull();
        assertThat(result).isInstanceOf(Map.class);
    }

    @Test
    void testDocumentCreation() {
        Document doc = documentService.createDocument(
                "Test Document",
                "Test Content",
                "Test Author"
        );

        assertThat(doc).isNotNull();
        assertThat(doc.getTitle()).isEqualTo("Test Document");
        assertThat(doc.getStatus()).isEqualTo("DRAFT");
    }

    @Test
    void testApplyDirectivesToDocument() {
        Document doc = documentService.createDocument(
                "Test Document",
                "Test Content",
                "Test Author"
        );

        var result = documentService.applyDirectives(
                doc.getId(),
                List.of("validation"),
                "testUser"
        );

        assertThat(result.getStatus()).isEqualTo("SUCCESS");
        assertThat(result.getResults()).containsKey("validation");
    }

    @Test
    void testPublishDocument() {
        Document doc = documentService.createDocument(
                "Test Document",
                "Test Content",
                "Test Author"
        );

        Document published = documentService.publishDocument(doc.getId());
        assertThat(published.getStatus()).isEqualTo("PUBLISHED");
    }
}
