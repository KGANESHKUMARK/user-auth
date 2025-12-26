package com.windsurf.auth.service.impl;

import com.windsurf.auth.dto.AuthResponse;
import com.windsurf.auth.service.AuthService;
import com.windsurf.auth.service.SupabaseService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final SupabaseService supabaseService;

    @Value("${auth.refresh-token.cookie.name:refreshToken}")
    private String refreshTokenCookieName;

    @Value("${auth.refresh-token.expiration:P7D}")
    private Duration refreshTokenExpiration;

    @Override
    public AuthResponse createSession(String accessToken, String refreshToken, HttpServletResponse response) {
        log.info("Creating session with access token");
        
        // Validate the access token with Supabase
        if (!supabaseService.validateToken(accessToken)) {
            throw new RuntimeException("Invalid access token");
        }

        // Set httpOnly refresh cookie
        Cookie cookie = new Cookie(refreshTokenCookieName, refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge((int) refreshTokenExpiration.toSeconds());
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);

        return new AuthResponse(accessToken, null);
    }

    @Override
    public AuthResponse refreshToken(HttpServletRequest request, HttpServletResponse response) {
        log.info("Refreshing access token");
        
        // Get refresh token from cookie
        String refreshToken = getRefreshTokenFromCookie(request);
        if (refreshToken == null) {
            throw new RuntimeException("No refresh token found");
        }

        // Get new access token from Supabase
        String newAccessToken = supabaseService.refreshAccessToken(refreshToken);
        String newRefreshToken = supabaseService.getNewRefreshToken(refreshToken);

        // Set new refresh cookie (rotation)
        Cookie cookie = new Cookie(refreshTokenCookieName, newRefreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge((int) refreshTokenExpiration.toSeconds());
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);

        return new AuthResponse(newAccessToken, null);
    }

    @Override
    public AuthResponse login(String email, String password, HttpServletResponse response) {
        log.info("Logging in user via Supabase password grant");
        var result = supabaseService.signInWithPassword(email, password);

        // Set httpOnly refresh cookie
        Cookie cookie = new Cookie(refreshTokenCookieName, result.refreshToken());
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge((int) refreshTokenExpiration.toSeconds());
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);

        return new AuthResponse(result.accessToken(), result.expiresInSeconds());
    }

    @Override
    public void logout(HttpServletResponse response) {
        log.info("Logging out user");
        
        // Clear refresh cookie
        Cookie cookie = new Cookie(refreshTokenCookieName, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        cookie.setAttribute("SameSite", "Strict");
        response.addCookie(cookie);
    }

    private String getRefreshTokenFromCookie(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (refreshTokenCookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
