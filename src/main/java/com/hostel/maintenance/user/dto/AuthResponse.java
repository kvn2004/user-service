package com.hostel.maintenance.user.dto;

public record AuthResponse(
        String token,
        UserSummaryResponse user
) {}
