package com.hostel.maintenance.user.service;

import com.hostel.maintenance.user.dto.AuthResponse;
import com.hostel.maintenance.user.dto.LoginRequest;
import com.hostel.maintenance.user.dto.RegisterRequest;
import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.entity.User;
import com.hostel.maintenance.user.exception.EmailAlreadyExistsException;
import com.hostel.maintenance.user.repository.UserRepository;
import com.hostel.maintenance.user.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtUtil jwtUtil;

    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(userRepository, passwordEncoder, jwtUtil);
    }

    @Test
    void register_withValidData_createsStudentRoleOnly() {
        RegisterRequest request = new RegisterRequest(
                "Nimal Perera", "nimal@hostel.lk", "password123", "A", "203");

        when(userRepository.existsByEmail("nimal@hostel.lk")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        when(jwtUtil.generateToken(any())).thenReturn("fake-jwt");

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(Role.STUDENT);
        assertThat(response.token()).isEqualTo("fake-jwt");
    }

    @Test
    void register_normalizesEmailToLowercase() {
        RegisterRequest request = new RegisterRequest(
                "Nimal Perera", "NIMAL@HOSTEL.LK", "password123", "A", "203");

        when(userRepository.existsByEmail("nimal@hostel.lk")).thenReturn(false);
        when(userRepository.save(any())).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        when(jwtUtil.generateToken(any())).thenReturn("token");

        authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("nimal@hostel.lk");
    }

    @Test
    void register_withDuplicateEmail_throwsEmailAlreadyExistsException() {
        RegisterRequest request = new RegisterRequest(
                "Nimal Perera", "taken@hostel.lk", "password123", "A", "203");

        when(userRepository.existsByEmail("taken@hostel.lk")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(EmailAlreadyExistsException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_withValidCredentials_returnsToken() {
        User stored = new User();
        stored.setId(UUID.randomUUID());
        stored.setEmail("nimal@hostel.lk");
        stored.setPasswordHash(passwordEncoder.encode("password123"));
        stored.setRole(Role.STUDENT);
        stored.setActive(true);

        when(userRepository.findByEmailAndActiveTrue("nimal@hostel.lk")).thenReturn(Optional.of(stored));
        when(jwtUtil.generateToken(stored)).thenReturn("jwt-token");

        AuthResponse response = authService.login(new LoginRequest("nimal@hostel.lk", "password123"));

        assertThat(response.token()).isEqualTo("jwt-token");
    }

    @Test
    void login_withWrongPassword_throwsBadCredentialsException() {
        User stored = new User();
        stored.setId(UUID.randomUUID());
        stored.setEmail("nimal@hostel.lk");
        stored.setPasswordHash(passwordEncoder.encode("correct-password"));
        stored.setActive(true);

        when(userRepository.findByEmailAndActiveTrue("nimal@hostel.lk")).thenReturn(Optional.of(stored));

        assertThatThrownBy(() -> authService.login(new LoginRequest("nimal@hostel.lk", "wrong-password")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void login_withUnknownEmail_throwsBadCredentialsException() {
        when(userRepository.findByEmailAndActiveTrue(anyString())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@hostel.lk", "pass")))
                .isInstanceOf(BadCredentialsException.class);
    }
}
