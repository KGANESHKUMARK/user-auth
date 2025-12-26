package com.windsurf.auth.service;

public interface SupabaseService {
    boolean validateToken(String accessToken);
    String refreshAccessToken(String refreshToken);
    String getNewRefreshToken(String refreshToken);
    boolean createUser(String email, String password, String fullName);
    SupabaseAuthResult signInWithPassword(String email, String password);

    record SupabaseAuthResult(String accessToken, String refreshToken, Integer expiresInSeconds) {}
}
