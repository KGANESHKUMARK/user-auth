package com.windsurf.auth.controller;

import com.windsurf.auth.entity.Profile;
import com.windsurf.auth.repository.ProfileRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Profile", description = "User profile management")
public class ProfileController {

    private final ProfileRepository profileRepository;

    @GetMapping
    @Operation(summary = "Get current user profile", description = "Returns the profile of the authenticated user")
    public ResponseEntity<Profile> getProfile(@AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("Getting profile for user: {}", userId);
        
        Profile profile = profileRepository.findActiveById(userId)
            .orElseThrow(() -> new RuntimeException("Profile not found"));
        
        return ResponseEntity.ok(profile);
    }

    @PutMapping
    @Operation(summary = "Update current user profile", description = "Updates the profile of the authenticated user")
    public ResponseEntity<Profile> updateProfile(
            @RequestBody Profile profileRequest,
            @AuthenticationPrincipal Jwt jwt) {
        UUID userId = UUID.fromString(jwt.getSubject());
        log.info("Updating profile for user: {}", userId);
        
        Profile profile = profileRepository.findActiveById(userId)
            .orElseThrow(() -> new RuntimeException("Profile not found"));
        
        // Update fields
        profile.setFullName(profileRequest.getFullName());
        profile.setMobileNumber(profileRequest.getMobileNumber());
        
        Profile updatedProfile = profileRepository.save(profile);
        return ResponseEntity.ok(updatedProfile);
    }

    @GetMapping("/all")
    @Operation(summary = "List all profiles (admin)")
    public ResponseEntity<List<Profile>> getAllProfiles() {
        List<Profile> profiles = profileRepository.findAll();
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get profile by id (admin)")
    public ResponseEntity<Profile> getProfileById(@PathVariable UUID id) {
        Profile profile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return ResponseEntity.ok(profile);
    }

    @PostMapping
    @Operation(summary = "Create profile (admin)")
    public ResponseEntity<Profile> createProfile(@RequestBody Profile profileRequest) {
        if (profileRequest.getId() == null) {
            profileRequest.setId(UUID.randomUUID());
        }
        profileRequest.setIsActive(true);
        Profile saved = profileRepository.save(profileRequest);
        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete profile (admin)", description = "Soft delete by default; hard delete when hard=true")
    public ResponseEntity<Void> deleteProfile(
            @PathVariable UUID id,
            @RequestParam(name = "hard", defaultValue = "false") boolean hard) {
        Profile profile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (hard) {
            profileRepository.delete(profile);
        } else {
            profile.setIsActive(false);
            profileRepository.save(profile);
        }
        return ResponseEntity.noContent().build();
    }
}
