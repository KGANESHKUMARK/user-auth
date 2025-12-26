package com.windsurf.auth.controller;

import com.windsurf.auth.dto.AuthRequest;
import com.windsurf.auth.dto.AuthResponse;
import com.windsurf.auth.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createSession_ValidRequest_ReturnsAuthResponse() throws Exception {
        AuthRequest request = new AuthRequest("access-token", "refresh-token");
        AuthResponse response = new AuthResponse("access-token", null);

        when(authService.createSession(eq("access-token"), eq("refresh-token"), any()))
            .thenReturn(response);

        mockMvc.perform(post("/auth/session")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token"));
    }

    @Test
    void refreshToken_ValidRequest_ReturnsAuthResponse() throws Exception {
        AuthResponse response = new AuthResponse("new-access-token", null);

        when(authService.refreshToken(any(), any())).thenReturn(response);

        mockMvc.perform(post("/auth/refresh")
                .with(jwt().jwt(builder -> builder.subject("test-user"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"));
    }

    @Test
    void logout_ValidRequest_ReturnsOk() throws Exception {
        mockMvc.perform(post("/auth/logout")
                .with(jwt().jwt(builder -> builder.subject("test-user"))))
                .andExpect(status().isOk());
    }
}
