package com.gracefulsoul.directives.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 문서 엔티티
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    private Long id;
    private String title;
    private String content;
    private String author;
    private String status; // DRAFT, PUBLISHED, ARCHIVED
    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
    private long createdAt;
    private long updatedAt;
}
