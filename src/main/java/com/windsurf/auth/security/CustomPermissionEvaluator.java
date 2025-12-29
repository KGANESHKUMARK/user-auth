package com.windsurf.auth.security;

import com.windsurf.auth.service.RbacService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
@RequiredArgsConstructor
public class CustomPermissionEvaluator implements PermissionEvaluator {

    private final RbacService rbacService;

    @Override
    public boolean hasPermission(Authentication authentication, Object targetId, Object permission) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        String userId = authentication.getName();
        String projectId = targetId != null ? targetId.toString() : "SYSTEM";
        String requiredPermission = permission.toString();

        try {
            // For system-level permissions, check if user has any admin role
            if ("SYSTEM".equals(projectId)) {
                return rbacService.getUserPermissions(userId, "SYSTEM").contains(requiredPermission);
            }

            // For project-level permissions
            return rbacService.getUserPermissions(userId, projectId).contains(requiredPermission);
        } catch (Exception e) {
            // If user or project not found, deny permission
            return false;
        }
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        return hasPermission(authentication, targetId, permission);
    }
}
