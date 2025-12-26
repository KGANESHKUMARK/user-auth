package com.windsurf.auth.service;

import com.windsurf.auth.dto.SignupRequest;
import com.windsurf.auth.dto.SignupResponse;
import com.windsurf.auth.dto.UserProfileResponse;
import java.util.List;

public interface UserService {
    
    SignupResponse signup(SignupRequest request);
    
    UserProfileResponse getUserProfile(String userId);
    
    List<UserProfileResponse> getAllProfiles();
}
