package com.hostel.maintenance.user.service;

import com.hostel.maintenance.user.dto.AuthResponse;
import com.hostel.maintenance.user.dto.LoginRequest;
import com.hostel.maintenance.user.dto.RegisterRequest;
import com.hostel.maintenance.user.dto.UserSummaryResponse;
import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.entity.User;
import com.hostel.maintenance.user.exception.EmailAlreadyExistsException;
import com.hostel.maintenance.user.repository.UserRepository;
import com.hostel.maintenance.user.security.JwtUtil;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email already registered: " + email);
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.STUDENT);
        user.setHostelBlock(request.hostelBlock().trim());
        user.setRoomNumber(request.roomNumber().trim());
        user.setActive(true);

        user = userRepository.save(user);
        return new AuthResponse(jwtUtil.generateToken(user), UserSummaryResponse.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmailAndActiveTrue(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        return new AuthResponse(jwtUtil.generateToken(user), UserSummaryResponse.from(user));
    }
}
