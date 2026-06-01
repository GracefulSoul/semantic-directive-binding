package com.gracefulsoul.directives.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.gracefulsoul.directives.core.DirectiveContext;
import com.gracefulsoul.directives.core.DirectiveProcessor;
import com.gracefulsoul.directives.model.DirectiveResult;
import com.gracefulsoul.directives.model.Document;

import java.util.*;

/**
 * 문서 서비스
 * 문서 처리 및 지시사항 적용
 */
@Slf4j
@Service
public class DocumentService {
    private final DirectiveProcessor directiveProcessor;
    private final Map<Long, Document> documents = new HashMap<>();
    private long documentCounter = 1;

    public DocumentService(DirectiveProcessor directiveProcessor) {
        this.directiveProcessor = directiveProcessor;
    }

    /**
     * 문서 생성
     */
    public Document createDocument(String title, String content, String author) {
        Document doc = Document.builder()
                .id(documentCounter++)
                .title(title)
                .content(content)
                .author(author)
                .status("DRAFT")
                .createdAt(System.currentTimeMillis())
                .updatedAt(System.currentTimeMillis())
                .build();

        documents.put(doc.getId(), doc);
        log.info("Document created: {} by {}", title, author);
        return doc;
    }

    /**
     * 문서 조회
     */
    public Optional<Document> getDocument(Long id) {
        return Optional.ofNullable(documents.get(id));
    }

    /**
     * 문서에 지시사항 적용
     */
    public DirectiveResult applyDirectives(Long documentId, List<String> directives, String userId) {
        long startTime = System.currentTimeMillis();

        Optional<Document> docOpt = getDocument(documentId);
        if (docOpt.isEmpty()) {
            return DirectiveResult.builder()
                    .status("FAILURE")
                    .errorMessage("Document not found: " + documentId)
                    .build();
        }

        Document doc = docOpt.get();

        // 컨텍스트 생성
        DirectiveContext context = DirectiveContext.builder()
                .contextId(UUID.randomUUID().toString())
                .userId(userId)
                .sourceType("document-service")
                .build();
        context.setAttribute("documentId", documentId);
        context.setAttribute("documentTitle", doc.getTitle());

        // 지시사항 실행
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("content", doc.getContent());
        parameters.put("title", doc.getTitle());

        try {
            Map<String, Object> results = directiveProcessor.executeSequence(directives, context, parameters);

            long executionTime = System.currentTimeMillis() - startTime;
            log.info("Directives applied to document {} in {}ms", documentId, executionTime);

            return DirectiveResult.builder()
                    .status("SUCCESS")
                    .results(results)
                    .executionTime(executionTime)
                    .build();
        } catch (Exception e) {
            log.error("Error applying directives to document: {}", documentId, e);
            return DirectiveResult.builder()
                    .status("FAILURE")
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    /**
     * 문서 발행
     */
    public Document publishDocument(Long id) {
        return getDocument(id).map(doc -> {
            doc.setStatus("PUBLISHED");
            doc.setUpdatedAt(System.currentTimeMillis());
            documents.put(id, doc);
            log.info("Document published: {}", id);
            return doc;
        }).orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
    }

    /**
     * 모든 문서 조회
     */
    public Collection<Document> getAllDocuments() {
        return documents.values();
    }
}
