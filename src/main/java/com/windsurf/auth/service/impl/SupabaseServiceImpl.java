package com.windsurf.auth.service.impl;

import com.windsurf.auth.service.SupabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupabaseServiceImpl implements SupabaseService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.service-role-key}")
    private String serviceRoleKey;

    @Override
    public boolean validateToken(String accessToken) {
        try {
            String url = supabaseUrl + "/auth/v1/user";
            var headers = new org.springframework.http.HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.set("apikey", serviceRoleKey);
            
            var entity = new org.springframework.http.HttpEntity<>(headers);
            var response = restTemplate.exchange(
                url, 
                org.springframework.http.HttpMethod.GET, 
                entity, 
                Map.class
            );
            
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Token validation failed", e);
            return false;
        }
    }

    @Override
    public String refreshAccessToken(String refreshToken) {
        try {
            String url = supabaseUrl + "/auth/v1/token?grant_type=refresh_token";
            var headers = new org.springframework.http.HttpHeaders();
            headers.set("apikey", serviceRoleKey);
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

            var body = Map.of("refresh_token", refreshToken);

            var entity = new org.springframework.http.HttpEntity<>(body, headers);
            var response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("Token refresh failed");
            }

            Map<String, Object> resp = response.getBody();
            String accessToken = (String) resp.get("access_token");
            String newRefreshToken = (String) resp.get("refresh_token");
            Integer expiresIn = resp.get("expires_in") instanceof Number
                    ? ((Number) resp.get("expires_in")).intValue()
                    : null;

            if (accessToken == null) {
                throw new RuntimeException("Missing access token in Supabase response");
            }

            log.info("Token refreshed successfully");
            return accessToken;
        } catch (org.springframework.web.client.HttpClientErrorException.TooManyRequests e) {
            log.warn("Supabase rate limit exceeded during token refresh: {}", e.getMessage());
            throw new RuntimeException("Rate limit exceeded. Please try again later.", e);
        } catch (Exception e) {
            log.error("Failed to refresh access token", e);
            throw new RuntimeException("Failed to refresh access token: " + e.getMessage(), e);
        }
    }

    @Override
    public String getNewRefreshToken(String refreshToken) {
        try {
            String url = supabaseUrl + "/auth/v1/token?grant_type=refresh_token";
            var headers = new org.springframework.http.HttpHeaders();
            headers.set("apikey", serviceRoleKey);
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
            
            var body = Map.of("refresh_token", refreshToken);
            var entity = new org.springframework.http.HttpEntity<>(body, headers);
            
            var response = restTemplate.exchange(
                url,
                org.springframework.http.HttpMethod.POST,
                entity,
                Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map<String, Object> responseBody = response.getBody();
                return (String) responseBody.get("refresh_token");
            }
        } catch (Exception e) {
            log.error("Failed to get new refresh token", e);
        }
        throw new RuntimeException("Failed to get new refresh token");
    }

    @Override
    public boolean createUser(String email, String password, String fullName) {
        try {
            String url = supabaseUrl + "/auth/v1/admin/users";
            var headers = new org.springframework.http.HttpHeaders();
            headers.set("apikey", serviceRoleKey);
            headers.set("Authorization", "Bearer " + serviceRoleKey);
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

            var body = Map.of(
                    "email", email,
                    "password", password,
                    "data", Map.of("full_name", fullName)
            );

            var entity = new org.springframework.http.HttpEntity<>(body, headers);
            var response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    entity,
                    Map.class
            );

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            log.error("Failed to create user in Supabase", e);
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    @Override
    public SupabaseAuthResult signInWithPassword(String email, String password) {
        try {
            String url = supabaseUrl + "/auth/v1/token?grant_type=password";
            var headers = new org.springframework.http.HttpHeaders();
            headers.set("apikey", serviceRoleKey);
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

            var body = Map.of(
                    "email", email,
                    "password", password
            );

            var entity = new org.springframework.http.HttpEntity<>(body, headers);
            var response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                throw new RuntimeException("Login failed");
            }

            Map<String, Object> resp = response.getBody();
            String accessToken = (String) resp.get("access_token");
            String refreshToken = (String) resp.get("refresh_token");
            Integer expiresIn = resp.get("expires_in") instanceof Number
                    ? ((Number) resp.get("expires_in")).intValue()
                    : null;

            if (accessToken == null || refreshToken == null) {
                throw new RuntimeException("Missing tokens in Supabase response");
            }

            log.info("User logged in successfully");
            return new SupabaseAuthResult(accessToken, refreshToken, expiresIn);
        } catch (org.springframework.web.client.HttpClientErrorException.TooManyRequests e) {
            log.warn("Supabase rate limit exceeded during login: {}", e.getMessage());
            throw new RuntimeException("Rate limit exceeded. Please try again later.", e);
        } catch (Exception e) {
            log.error("Failed to sign in with password", e);
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }
}
