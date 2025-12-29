package com.windsurf.auth.service.impl;

import com.windsurf.auth.dto.RoleAssignmentRequest;
import com.windsurf.auth.dto.RoleAssignmentResponse;
import com.windsurf.auth.entity.Role;
import com.windsurf.auth.entity.UserRole;
import com.windsurf.auth.entity.UserRole.UserRoleId;
import com.windsurf.auth.entity.Permission;
import com.windsurf.auth.repository.RoleRepository;
import com.windsurf.auth.repository.PermissionRepository;
import com.windsurf.auth.repository.UserRoleRepository;
import com.windsurf.auth.service.RbacService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RbacServiceImpl implements RbacService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRoleRepository userRoleRepository;

    @Override
    public RoleAssignmentResponse assignRole(RoleAssignmentRequest request) {
        // Validate role exists
        Role role = roleRepository.findById(Integer.valueOf(request.getRoleId()))
                .orElseThrow(() -> new IllegalArgumentException("Role not found"));

        // Create or update UserRole
        UserRoleId userRoleId = new UserRoleId(UUID.fromString(request.getUserId()), role.getId(), UUID.fromString(request.getProjectId()));
        UserRole userRole = UserRole.builder()
                .id(userRoleId)
                .role(role)
                .assignedAt(LocalDateTime.now())
                .build();

        userRoleRepository.save(userRole);

        RoleAssignmentResponse response = new RoleAssignmentResponse();
        response.setUserId(request.getUserId());
        response.setProjectId(request.getProjectId());
        response.setRoleId(request.getRoleId());
        response.setAssignedAt(userRole.getAssignedAt());
        response.setSuccess(true);

        log.info("Assigned role {} to user {} in project {}", role.getId(), request.getUserId(), request.getProjectId());

        return response;
    }

    @Override
    public void removeRole(String userId, String projectId, String roleId) {
        UserRoleId userRoleId = new UserRoleId(UUID.fromString(userId), Integer.valueOf(roleId), UUID.fromString(projectId));
        if (!userRoleRepository.existsById(userRoleId)) {
            throw new IllegalArgumentException("UserRole assignment not found");
        }
        userRoleRepository.deleteById(userRoleId);
        log.info("Removed role {} from user {} in project {}", roleId, userId, projectId);
    }

    @Override
    public List<String> getUserPermissions(String userId, String projectId) {
        return userRoleRepository.findPermissionsByUserIdAndProjectId(UUID.fromString(userId), UUID.fromString(projectId));
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }
}
