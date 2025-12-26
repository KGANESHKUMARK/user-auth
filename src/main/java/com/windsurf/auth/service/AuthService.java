package com.windsurf.auth.service;

import com.windsurf.auth.dto.AuthResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    AuthResponse createSession(String accessToken, String refreshToken, HttpServletResponse response);
    AuthResponse refreshToken(HttpServletRequest request, HttpServletResponse response);
    void logout(HttpServletResponse response);
    AuthResponse login(String email, String password, HttpServletResponse response);
}
