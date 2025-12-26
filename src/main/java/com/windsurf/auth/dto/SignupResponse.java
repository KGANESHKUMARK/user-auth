package com.windsurf.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "User signup response")
public class SignupResponse {
    
    @Schema(example = "true")
    private boolean success;
    
    @Schema(example = "User registered successfully")
    private String message;
    
    @Schema(example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;
    
    @Schema(example = "user@example.com")
    private String email;
}
