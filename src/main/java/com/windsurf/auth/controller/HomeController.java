package com.windsurf.auth.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> response = new HashMap<>();
        response.put("service", "Pluggable Auth Service");
        response.put("status", "UP");
        response.put("version", "1.0.0");
        response.put("timestamp", LocalDateTime.now());
        response.put("description", "Pluggable authentication and authorization service with RBAC and multi-tenant support");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("health", "/actuator/health");
        endpoints.put("api-docs", "/v3/api-docs");
        endpoints.put("swagger-ui", "/swagger-ui.html");
        endpoints.put("auth", "/auth/**");
        endpoints.put("profiles", "/profile/**");
        
        response.put("endpoints", endpoints);
        return response;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", LocalDateTime.now());
        response.put("database", "Connected to Supabase PostgreSQL");
        return response;
    }
}
