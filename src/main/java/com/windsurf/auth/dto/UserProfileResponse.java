package com.windsurf.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "User profile response")
public class UserProfileResponse {
    
    @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;
    
    @Schema(example = "user@example.com")
    private String email;
    
    @Schema(example = "John Doe")
    private String fullName;
    
    @Schema(example = "2023-12-26T10:00:00")
    private LocalDateTime createdAt;
    
    @Schema(example = "APP_MANAGER")
    private String role;
}
