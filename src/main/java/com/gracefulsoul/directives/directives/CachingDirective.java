package com.gracefulsoul.directives.directives;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.gracefulsoul.directives.annotations.Directive;
import com.gracefulsoul.directives.core.DirectiveContext;
import com.gracefulsoul.directives.core.SemanticDirective;

/**
 * 캐싱 지시사항
 * 처리 결과를 캐싱하여 성능 최적화
 */
@Slf4j
@Directive(
        name = "caching",
        description = "결과 캐싱 및 성능 최적화",
        priority = 50
)
public class CachingDirective implements SemanticDirective {
    private static final String CACHE_KEY = "cacheKey";
    private static final String CACHE_TTL = "cacheTTL";

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    private static class CacheEntry {
        Object value;
        long expirationTime;

        CacheEntry(Object value, long ttl) {
            this.value = value;
            this.expirationTime = System.currentTimeMillis() + ttl;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }
    }

    @Override
    public String getName() {
        return "caching";
    }

    @Override
    public Object execute(DirectiveContext context, Map<String, Object> parameters) {
        String cacheKey = (String) parameters.get(CACHE_KEY);
        long cacheTTL = ((Number) parameters.getOrDefault(CACHE_TTL, 300000)).longValue(); // 5분 기본값

        log.info("Processing cache for key: {} with TTL: {}ms", cacheKey, cacheTTL);

        CacheEntry entry = cache.get(cacheKey);

        Map<String, Object> cacheResult = new HashMap<>();

        if (entry != null && !entry.isExpired()) {
            cacheResult.put("hit", true);
            cacheResult.put("value", entry.value);
            log.debug("Cache hit for key: {}", cacheKey);
        } else {
            cacheResult.put("hit", false);
            cache.put(cacheKey, new CacheEntry(cacheResult, cacheTTL));
            log.debug("Cache miss for key: {}", cacheKey);
        }

        return cacheResult;
    }

    /**
     * 캐시 항목 저장
     */
    public void cacheValue(String key, Object value, long ttl) {
        cache.put(key, new CacheEntry(value, ttl));
    }

    /**
     * 캐시 초기화
     */
    public void clearCache() {
        cache.clear();
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public int getPriority() {
        return 50;
    }

    @Override
    public Map<String, String> getMetadata() {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("category", "performance");
        metadata.put("version", "1.0");
        return metadata;
    }
}
