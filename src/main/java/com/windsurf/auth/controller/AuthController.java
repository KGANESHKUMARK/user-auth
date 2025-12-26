package com.windsurf.auth.controller;

import com.windsurf.auth.dto.AuthRequest;
import com.windsurf.auth.dto.AuthResponse;
import com.windsurf.auth.service.AuthService;
import com.windsurf.auth.dto.LoginRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication endpoints")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login with email/password", description = "Returns access token and sets httpOnly refresh cookie")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response) {
        log.info("Login request for {}", request.email());
        AuthResponse authResponse = authService.login(request.email(), request.password(), response);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/session")
    @Operation(summary = "Create session", description = "Create session with httpOnly refresh cookie")
    public ResponseEntity<AuthResponse> createSession(
            @Valid @RequestBody AuthRequest request,
            HttpServletResponse response) {
        log.info("Creating session for user");
        AuthResponse authResponse = authService.createSession(request.accessToken(), request.refreshToken(), response);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Refresh access token from httpOnly cookie")
    public ResponseEntity<AuthResponse> refreshToken(
            HttpServletRequest request,
            HttpServletResponse response) {
        log.info("Refreshing access token");
        AuthResponse authResponse = authService.refreshToken(request, response);
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout", description = "Clear httpOnly refresh cookie")
    public ResponseEntity<Void> logout(HttpServletResponse response) {
        log.info("Logging out user");
        authService.logout(response);
        return ResponseEntity.ok().build();
    }
}
