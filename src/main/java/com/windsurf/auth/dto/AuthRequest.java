package com.windsurf.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
    @NotBlank String accessToken,
    @NotBlank String refreshToken
) {}
