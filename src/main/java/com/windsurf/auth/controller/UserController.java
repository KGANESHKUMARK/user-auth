package com.windsurf.auth.controller;

import com.windsurf.auth.dto.SignupRequest;
import com.windsurf.auth.dto.SignupResponse;
import com.windsurf.auth.dto.UserProfileResponse;
import com.windsurf.auth.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User signup and management APIs")
public class UserController {

    private final UserService userService;

    @PostMapping("/signup")
    @Operation(summary = "Register new user with Supabase")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        SignupResponse response = userService.signup(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile/{userId}")
    @Operation(summary = "Get user profile by ID")
    @PreAuthorize("hasPermission('USER', 'READ')")
    public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable String userId) {
        UserProfileResponse profile = userService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/profiles")
    @Operation(summary = "List all user profiles (admin only)")
    @PreAuthorize("hasPermission('SYSTEM', 'READ')")
    public ResponseEntity<List<UserProfileResponse>> getAllProfiles() {
        List<UserProfileResponse> profiles = userService.getAllProfiles();
        return ResponseEntity.ok(profiles);
    }
}
