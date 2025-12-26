package com.windsurf.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Project creation/update request")
public class ProjectRequest {
    
    @NotBlank(message = "Project name is required")
    @Schema(example = "My Project")
    private String name;
    
    @Schema(example = "Project description")
    private String description;
}
