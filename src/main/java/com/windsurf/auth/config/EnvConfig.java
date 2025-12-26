package com.windsurf.auth.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Configuration
public class EnvConfig {

    @PostConstruct
    public void configureEnv() {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        
        // Get values from .env.local (only set if present to avoid overriding application.yml defaults)
        String dbUrl = dotenv.get("SPRING_DATASOURCE_URL", "");
        String dbUsername = dotenv.get("SPRING_DATASOURCE_USERNAME", "");
        String dbPassword = dotenv.get("SPRING_DATASOURCE_PASSWORD", "");
        String supabaseUrl = dotenv.get("SUPABASE_URL", "");
        String supabaseKey = dotenv.get("SUPABASE_SERVICE_ROLE_KEY", "");
        
        // Debug logging
        System.out.println("=== Database Configuration ===");
        System.out.println("URL: " + (dbUrl.isEmpty() ? "EMPTY" : dbUrl));
        System.out.println("Username: " + (dbUsername.isEmpty() ? "EMPTY" : dbUsername));
        System.out.println("Password: " + (dbPassword.isEmpty() ? "EMPTY" : "***SET***"));
        System.out.println("Supabase URL: " + (supabaseUrl.isEmpty() ? "EMPTY" : supabaseUrl));
        System.out.println("Supabase Key: " + (supabaseKey.isEmpty() ? "EMPTY" : "***SET***"));
        
        // Set system properties only when provided
        if (dbUrl != null && !dbUrl.isEmpty()) {
            System.setProperty("spring.datasource.url", dbUrl);
        }
        if (dbUsername != null && !dbUsername.isEmpty()) {
            System.setProperty("spring.datasource.username", dbUsername);
        }
        if (dbPassword != null && !dbPassword.isEmpty()) {
            System.setProperty("spring.datasource.password", dbPassword);
        }
        if (supabaseUrl != null && !supabaseUrl.isEmpty()) {
            System.setProperty("supabase.url", supabaseUrl);
        }
        if (supabaseKey != null && !supabaseKey.isEmpty()) {
            System.setProperty("supabase.service-role-key", supabaseKey);
        }
    }
}
