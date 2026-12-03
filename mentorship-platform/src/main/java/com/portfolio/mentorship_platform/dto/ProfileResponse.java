package com.portfolio.mentorship_platform.dto;



import java.time.LocalDateTime;

public record ProfileResponse(
        Long profileId,
        Long userId,
        String name,
        String email,
        String role,
        String bio,
        String skills,
        String experience,
        String creativeInterests,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

