package com.windsurf.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Role assignment response")
public class RoleAssignmentResponse {
    
    @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;
    
    @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
    private String projectId;
    
    @Schema(example = "APP_MANAGER")
    private String roleId;
    
    @Schema(example = "true")
    private boolean success;
    
    @Schema(example = "2023-12-26T10:00:00")
    private LocalDateTime assignedAt;
}
