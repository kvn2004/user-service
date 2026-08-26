package com.hostel.maintenance.user.dto;

import com.hostel.maintenance.user.entity.Role;
import com.hostel.maintenance.user.entity.User;

import java.util.UUID;

public record PublicProfileResponse(
        UUID id,
        String fullName,
        Role role,
        String hostelBlock,
        String roomNumber
) {
    public static PublicProfileResponse from(User user) {
        return new PublicProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getRole(),
                user.getHostelBlock(),
                user.getRoomNumber()
        );
    }
}
