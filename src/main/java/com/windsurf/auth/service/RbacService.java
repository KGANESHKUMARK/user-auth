package com.windsurf.auth.service;

import com.windsurf.auth.dto.RoleAssignmentRequest;
import com.windsurf.auth.dto.RoleAssignmentResponse;
import com.windsurf.auth.entity.Role;
import com.windsurf.auth.entity.Permission;
import java.util.List;

public interface RbacService {
    
    RoleAssignmentResponse assignRole(RoleAssignmentRequest request);
    
    void removeRole(String userId, String projectId, String roleId);
    
    List<String> getUserPermissions(String userId, String projectId);
    
    List<Role> getAllRoles();
    
    List<Permission> getAllPermissions();
}
