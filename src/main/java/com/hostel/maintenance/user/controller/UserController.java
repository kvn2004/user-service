package com.hostel.maintenance.user.controller;

import com.hostel.maintenance.user.dto.PublicProfileResponse;
import com.hostel.maintenance.user.dto.UserSummaryResponse;
import com.hostel.maintenance.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserSummaryResponse> getMe(Authentication authentication) {
        return ResponseEntity.ok(userService.getMe(authentication.getName()));
    }

    @GetMapping("/technicians")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserSummaryResponse>> getTechnicians() {
        return ResponseEntity.ok(userService.getActiveTechnicians());
    }

    @GetMapping("/{id}/public-profile")
    public ResponseEntity<PublicProfileResponse> getPublicProfile(@PathVariable String id) {
        return ResponseEntity.ok(userService.getPublicProfile(id));
    }
}
