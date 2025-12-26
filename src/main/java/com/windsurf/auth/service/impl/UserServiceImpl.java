package com.windsurf.auth.service.impl;

import com.windsurf.auth.dto.SignupRequest;
import com.windsurf.auth.dto.SignupResponse;
import com.windsurf.auth.dto.UserProfileResponse;
import com.windsurf.auth.service.UserService;
import com.windsurf.auth.service.SupabaseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final SupabaseService supabaseService;

    @Override
    public SignupResponse signup(SignupRequest request) {
        try {
            // Call Supabase to create user
            boolean success = supabaseService.createUser(request.getEmail(), request.getPassword(), request.getFullName());
            
            SignupResponse response = new SignupResponse();
            response.setSuccess(success);
            response.setMessage(success ? "User registered successfully" : "Failed to register user");
            
            if (success) {
                response.setUserId(UUID.randomUUID().toString()); // In real implementation, get from Supabase response
                response.setEmail(request.getEmail());
            }
            
            return response;
        } catch (Exception e) {
            log.error("Error during user signup", e);
            SignupResponse response = new SignupResponse();
            response.setSuccess(false);
            response.setMessage("Registration failed: " + e.getMessage());
            return response;
        }
    }

    @Override
    public UserProfileResponse getUserProfile(String userId) {
        // Implementation to get user profile from database
        UserProfileResponse response = new UserProfileResponse();
        response.setId(userId);
        response.setEmail("user@example.com"); // Fetch from database
        response.setFullName("John Doe"); // Fetch from database
        response.setCreatedAt(LocalDateTime.now());
        return response;
    }

    @Override
    public java.util.List<UserProfileResponse> getAllProfiles() {
        // Implementation to get all profiles (admin only)
        return java.util.List.of();
    }
}
