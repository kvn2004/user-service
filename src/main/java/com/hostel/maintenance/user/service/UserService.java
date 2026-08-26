package com.hostel.maintenance.user.service;

import com.hostel.maintenance.user.dto.PublicProfileResponse;
import com.hostel.maintenance.user.dto.UserSummaryResponse;
import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.entity.User;
import com.hostel.maintenance.user.exception.UserNotFoundException;
import com.hostel.maintenance.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getMe(String userId) {
        User user = findActiveUser(userId);
        return UserSummaryResponse.from(user);
    }

    @Transactional(readOnly = true)
    public List<UserSummaryResponse> getActiveTechnicians() {
        return userRepository.findByRoleAndActiveTrue(Role.TECHNICIAN)
                .stream()
                .map(UserSummaryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PublicProfileResponse getPublicProfile(String userId) {
        User user = findActiveUser(userId);
        return PublicProfileResponse.from(user);
    }

    private User findActiveUser(String userId) {
        UUID uuid = UUID.fromString(userId);
        return userRepository.findById(uuid)
                .filter(User::isActive)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
    }
}
