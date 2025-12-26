package com.windsurf.auth.dto;

public record AuthResponse(String accessToken, Integer expiresInSeconds) {}
