package com.windsurf.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "User signup request")
public class SignupRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Schema(example = "user@example.com")
    private String email;
    
    @NotBlank(message = "Password is required")
    @Schema(example = "SecurePass123!")
    private String password;
    
    @NotBlank(message = "Name is required")
    @Schema(example = "John Doe")
    private String fullName;
}
