package com.hostel.maintenance.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hostel.maintenance.user.dto.AuthResponse;
import com.hostel.maintenance.user.dto.LoginRequest;
import com.hostel.maintenance.user.dto.RegisterRequest;
import com.hostel.maintenance.user.dto.UserSummaryResponse;
import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.exception.EmailAlreadyExistsException;
import com.hostel.maintenance.user.config.SecurityConfig;
import com.hostel.maintenance.user.security.JwtUtil;
import com.hostel.maintenance.user.security.UserDetailsServiceImpl;
import com.hostel.maintenance.user.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "jwt.secret=test-secret-value-that-is-at-least-32-chars",
    "jwt.expiration-ms=86400000"
})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    private static final UserSummaryResponse STUDENT_SUMMARY = new UserSummaryResponse(
            UUID.randomUUID(), "Nimal Perera", "nimal@hostel.lk", Role.STUDENT, "A", "203");

    @Test
    void register_withValidBody_returns201AndToken() throws Exception {
        when(authService.register(any())).thenReturn(new AuthResponse("jwt-token", STUDENT_SUMMARY));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterRequest(
                                "Nimal Perera", "nimal@hostel.lk", "password123", "A", "203"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.user.role").value("STUDENT"));
    }

    @Test
    void register_withMissingEmail_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"fullName":"Nimal","password":"pass1234","hostelBlock":"A","roomNumber":"203"}
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void register_withShortPassword_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterRequest(
                                "Nimal Perera", "nimal@hostel.lk", "short", "A", "203"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void register_withDuplicateEmail_returns409() throws Exception {
        when(authService.register(any())).thenThrow(new EmailAlreadyExistsException("Email already registered"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterRequest(
                                "Nimal Perera", "taken@hostel.lk", "password123", "A", "203"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("CONFLICT"));
    }

    @Test
    void login_withValidCredentials_returns200AndToken() throws Exception {
        when(authService.login(any())).thenReturn(new AuthResponse("jwt-token", STUDENT_SUMMARY));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new LoginRequest("nimal@hostel.lk", "password123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"));
    }

    @Test
    void login_withMissingPassword_returns400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nimal@hostel.lk\"}"))
                .andExpect(status().isBadRequest());
    }
}
