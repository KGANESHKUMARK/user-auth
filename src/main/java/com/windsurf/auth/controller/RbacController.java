package com.windsurf.auth.controller;

import com.windsurf.auth.dto.RoleAssignmentRequest;
import com.windsurf.auth.dto.RoleAssignmentResponse;
import com.windsurf.auth.entity.Role;
import com.windsurf.auth.entity.Permission;
import com.windsurf.auth.service.RbacService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
//  import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/rbac")
@RequiredArgsConstructor
@Tag(name = "RBAC Management", description = "Role-based access control management APIs")
public class RbacController {

    private final RbacService rbacService;

    @PostMapping("/assign-role")
    @Operation(summary = "Assign role to user in project")
//  @PreAuthorize("hasPermission('PROJECT', 'MANAGE_ROLES')")
    public ResponseEntity<RoleAssignmentResponse> assignRole(@Valid @RequestBody RoleAssignmentRequest request) {
        RoleAssignmentResponse response = rbacService.assignRole(request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/remove-role")
    @Operation(summary = "Remove role assignment")
//  @PreAuthorize("hasPermission('PROJECT', 'MANAGE_ROLES')")
    public ResponseEntity<Void> removeRole(
            @RequestParam String userId,
            @RequestParam String projectId,
            @RequestParam String roleId) {
        rbacService.removeRole(userId, projectId, roleId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/user-permissions/{userId}/{projectId}")
    @Operation(summary = "Get user permissions in project")
//  @PreAuthorize("hasPermission('PROJECT', 'READ')")
    public ResponseEntity<List<String>> getUserPermissions(
            @PathVariable String userId,
            @PathVariable String projectId) {
        List<String> permissions = rbacService.getUserPermissions(userId, projectId);
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/roles")
    @Operation(summary = "List all available roles")
//  @PreAuthorize("hasPermission('SYSTEM', 'READ')")
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = rbacService.getAllRoles();
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/permissions")
    @Operation(summary = "List all available permissions")
//  @PreAuthorize("hasPermission('SYSTEM', 'READ')")
    public ResponseEntity<List<Permission>> getAllPermissions() {
        List<Permission> permissions = rbacService.getAllPermissions();
        return ResponseEntity.ok(permissions);
    }
}
