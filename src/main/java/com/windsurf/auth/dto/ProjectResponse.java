package com.windsurf.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "Project response")
public class ProjectResponse {
    
    @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;
    
    @Schema(example = "My Project")
    private String name;
    
    @Schema(example = "Project description")
    private String description;
    
    @Schema(example = "2023-12-26T10:00:00")
    private LocalDateTime createdAt;
    
    @Schema(example = "2023-12-26T10:00:00")
    private LocalDateTime updatedAt;
    
    @Schema(example = "current-user")
    private String createdBy;
}
