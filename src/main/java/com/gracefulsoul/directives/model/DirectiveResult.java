package com.gracefulsoul.directives.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 지시사항 처리 결과
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DirectiveResult {
    private String status; // SUCCESS, FAILURE, PARTIAL
    private Map<String, Object> results;
    private String errorMessage;
    private long executionTime;
}
