package com.gracefulsoul.directives.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.gracefulsoul.directives.core.DirectiveContext;
import com.gracefulsoul.directives.core.DirectiveProcessor;
import com.gracefulsoul.directives.core.DirectiveRegistry;
import com.gracefulsoul.directives.model.DirectiveResult;
import com.gracefulsoul.directives.model.Document;
import com.gracefulsoul.directives.service.DocumentService;

import java.util.*;

/**
 * 문서 관리 컨트롤러
 */
@Slf4j
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService documentService;
    private final DirectiveProcessor directiveProcessor;
    private final DirectiveRegistry directiveRegistry;

    /**
     * 문서 생성
     */
    @PostMapping
    public ResponseEntity<Document> createDocument(
            @RequestBody CreateDocumentRequest request) {
        Document doc = documentService.createDocument(
                request.getTitle(),
                request.getContent(),
                request.getAuthor()
        );
        return ResponseEntity.ok(doc);
    }

    /**
     * 문서 조회
     */
    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocument(@PathVariable Long id) {
        return documentService.getDocument(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 모든 문서 조회
     */
    @GetMapping
    public ResponseEntity<Collection<Document>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    /**
     * 문서에 지시사항 적용
     */
    @PostMapping("/{id}/apply-directives")
    public ResponseEntity<DirectiveResult> applyDirectives(
            @PathVariable Long id,
            @RequestBody ApplyDirectivesRequest request) {
        DirectiveResult result = documentService.applyDirectives(
                id,
                request.getDirectives(),
                request.getUserId()
        );
        return ResponseEntity.ok(result);
    }

    /**
     * 문서 발행
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<Document> publishDocument(@PathVariable Long id) {
        Document doc = documentService.publishDocument(id);
        return ResponseEntity.ok(doc);
    }

    /**
     * 등록된 지시사항 조회
     */
    @GetMapping("/directives/list")
    public ResponseEntity<Map<String, Object>> listDirectives() {
        Map<String, Object> response = new HashMap<>();
        response.put("total", directiveRegistry.size());
        response.put("directives", directiveRegistry.getAllDirectives().stream()
                .map(d -> Map.of(
                        "name", d.getName(),
                        "priority", d.getPriority(),
                        "metadata", d.getMetadata()
                ))
                .toList());
        return ResponseEntity.ok(response);
    }

    /**
     * 특정 지시사항 실행
     */
    @PostMapping("/directives/{directiveName}/execute")
    public ResponseEntity<Object> executeDirective(
            @PathVariable String directiveName,
            @RequestBody ExecuteDirectiveRequest request) {
        DirectiveContext context = DirectiveContext.builder()
                .contextId(UUID.randomUUID().toString())
                .userId(request.getUserId())
                .sourceType("rest-api")
                .build();

        try {
            Object result = directiveProcessor.execute(
                    directiveName,
                    context,
                    request.getParameters()
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error executing directive: {}", directiveName, e);
            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }

    // ============ Request/Response Classes ============

    @lombok.Data
    public static class CreateDocumentRequest {
        private String title;
        private String content;
        private String author;
    }

    @lombok.Data
    public static class ApplyDirectivesRequest {
        private List<String> directives;
        private String userId;
    }

    @lombok.Data
    public static class ExecuteDirectiveRequest {
        private String userId;
        private Map<String, Object> parameters;
    }
}
