package com.hostel.maintenance.user.dto;

import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.entity.User;

import java.util.UUID;

public record UserSummaryResponse(
        UUID id,
        String fullName,
        String email,
        Role role,
        String hostelBlock,
        String roomNumber
) {
    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getHostelBlock(),
                user.getRoomNumber()
        );
    }
}
