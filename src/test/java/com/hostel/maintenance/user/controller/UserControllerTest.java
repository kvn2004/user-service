package com.hostel.maintenance.user.controller;

import com.hostel.maintenance.user.config.SecurityConfig;
import com.hostel.maintenance.user.dto.UserSummaryResponse;
import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.security.JwtUtil;
import com.hostel.maintenance.user.security.UserDetailsServiceImpl;
import com.hostel.maintenance.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
    "jwt.secret=test-secret-value-that-is-at-least-32-chars",
    "jwt.expiration-ms=86400000"
})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UserSummaryResponse STUDENT = new UserSummaryResponse(
            USER_ID, "Nimal Perera", "nimal@hostel.lk", Role.STUDENT, "A", "203");
    private static final UserSummaryResponse TECH = new UserSummaryResponse(
            UUID.randomUUID(), "Kasun Silva", "kasun@hostel.lk", Role.TECHNICIAN, "B", "101");

    @Test
    void getMe_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user-uuid-123", roles = "STUDENT")
    void getMe_whenAuthenticated_returnsUserSummary() throws Exception {
        when(userService.getMe("user-uuid-123")).thenReturn(STUDENT);

        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Nimal Perera"))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void getTechnicians_asStudent_returns403() throws Exception {
        mockMvc.perform(get("/api/users/technicians"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getTechnicians_asAdmin_returnsList() throws Exception {
        when(userService.getActiveTechnicians()).thenReturn(List.of(TECH));

        mockMvc.perform(get("/api/users/technicians"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].role").value("TECHNICIAN"))
                .andExpect(jsonPath("$[0].fullName").value("Kasun Silva"));
    }

    @Test
    void getTechnicians_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/users/technicians"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "TECHNICIAN")
    void getTechnicians_asTechnician_returns403() throws Exception {
        mockMvc.perform(get("/api/users/technicians"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getPublicProfile_withValidId_returnsProfile() throws Exception {
        when(userService.getPublicProfile(anyString())).thenReturn(
                new com.hostel.maintenance.user.dto.PublicProfileResponse(
                        USER_ID, "Nimal Perera", Role.STUDENT, "A", "203"));

        mockMvc.perform(get("/api/users/{id}/public-profile", USER_ID.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Nimal Perera"));
    }
}
