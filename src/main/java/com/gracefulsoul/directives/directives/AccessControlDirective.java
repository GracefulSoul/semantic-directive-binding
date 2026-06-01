package com.gracefulsoul.directives.directives;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.gracefulsoul.directives.annotations.Directive;
import com.gracefulsoul.directives.core.DirectiveContext;
import com.gracefulsoul.directives.core.SemanticDirective;

/**
 * 접근 제어 지시사항
 * 사용자 권한 기반 접근 제어
 */
@Slf4j
@Directive(
        name = "access-control",
        description = "사용자 권한 기반 접근 제어",
        priority = 110
)
public class AccessControlDirective implements SemanticDirective {
    private static final String REQUIRED_ROLES = "requiredRoles";

    private static final Set<String> ADMIN_USERS = Set.of("admin", "root");
    private static final Set<String> EDITOR_USERS = Set.of("editor", "contributor");

    @Override
    public String getName() {
        return "access-control";
    }

    @Override
    public Object execute(DirectiveContext context, Map<String, Object> parameters) {
        String userId = context.getUserId();
        @SuppressWarnings("unchecked")
        Set<String> requiredRoles = (Set<String>) parameters.getOrDefault(REQUIRED_ROLES, Set.of());

        log.info("Checking access control for user: {} with required roles: {}", userId, requiredRoles);

        Map<String, Object> accessResult = new HashMap<>();
        Set<String> userRoles = getUserRoles(userId);

        boolean hasAccess = requiredRoles.isEmpty() || userRoles.stream()
                .anyMatch(requiredRoles::contains);

        accessResult.put("hasAccess", hasAccess);
        accessResult.put("userRoles", userRoles);
        accessResult.put("requiredRoles", requiredRoles);

        return accessResult;
    }

    private Set<String> getUserRoles(String userId) {
        if (ADMIN_USERS.contains(userId)) {
            return Set.of("admin", "read", "write", "delete");
        } else if (EDITOR_USERS.contains(userId)) {
            return Set.of("editor", "read", "write");
        } else {
            return Set.of("read");
        }
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public int getPriority() {
        return 110;
    }

    @Override
    public Map<String, String> getMetadata() {
        Map<String, String> metadata = new HashMap<>();
        metadata.put("category", "security");
        metadata.put("version", "1.0");
        return metadata;
    }
}
