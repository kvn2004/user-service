package com.hostel.maintenance.user.security;

import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.entity.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private static final String SECRET = "test-secret-value-that-is-at-least-32-chars-ok";
    private JwtUtil jwtUtil;
    private User testUser;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET, 3_600_000L);
        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("student@hostel.lk");
        testUser.setFullName("Nimal Perera");
        testUser.setRole(Role.STUDENT);
        testUser.setHostelBlock("A");
        testUser.setRoomNumber("203");
        testUser.setActive(true);
    }

    @Test
    void generatedToken_containsCorrectSubject() {
        String token = jwtUtil.generateToken(testUser);
        assertThat(jwtUtil.extractSubject(token)).isEqualTo(testUser.getId().toString());
    }

    @Test
    void generatedToken_containsEmailRoleAndFullName() {
        String token = jwtUtil.generateToken(testUser);
        Claims claims = jwtUtil.extractAllClaims(token);

        assertThat(claims.get("email", String.class)).isEqualTo("student@hostel.lk");
        assertThat(claims.get("role", String.class)).isEqualTo("STUDENT");
        assertThat(claims.get("fullName", String.class)).isEqualTo("Nimal Perera");
    }

    @Test
    void validToken_passesValidation() {
        String token = jwtUtil.generateToken(testUser);
        assertThat(jwtUtil.isTokenValid(token)).isTrue();
    }

    @Test
    void tamperedToken_failsValidation() {
        String token = jwtUtil.generateToken(testUser) + "tampered";
        assertThat(jwtUtil.isTokenValid(token)).isFalse();
    }

    @Test
    void expiredToken_failsValidation() {
        JwtUtil shortLivedJwt = new JwtUtil(SECRET, -1000L); // already expired
        String token = shortLivedJwt.generateToken(testUser);
        assertThat(jwtUtil.isTokenValid(token)).isFalse();
    }

    @Test
    void tokenSignedWithDifferentSecret_failsValidation() {
        JwtUtil otherJwt = new JwtUtil("other-secret-value-at-least-32-chars-ok", 3_600_000L);
        String token = otherJwt.generateToken(testUser);
        assertThat(jwtUtil.isTokenValid(token)).isFalse();
    }
}
