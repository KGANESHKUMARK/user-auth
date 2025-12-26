package com.windsurf.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Role assignment request")
public class RoleAssignmentRequest {
    
    @NotBlank(message = "User ID is required")
    @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;
    
    @NotBlank(message = "Project ID is required")
    @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
    private String projectId;
    
    @NotBlank(message = "Role ID is required")
    @Schema(example = "APP_MANAGER")
    private String roleId;
}
