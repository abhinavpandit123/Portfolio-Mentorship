package com.portfolio.mentorship_platform.dto;

import com.portfolio.mentorship_platform.entity.MentorProfile;

import java.time.LocalDateTime;

public record MentorResponse(
        Long mentorProfileId,
        Long userId,
        String name,
        String email,
        String role,
        String expertise,
        String specialization,
        Integer yearsOfExperience,
        String qualifications,
        String achievements,
        Boolean mentorshipAvailable,
        String availabilityDetails,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static MentorResponse from(MentorProfile mentorProfile) {
        return new MentorResponse(
                mentorProfile.getId(),
                mentorProfile.getUser().getId(),
                mentorProfile.getUser().getName(),
                mentorProfile.getUser().getEmail(),
                mentorProfile.getUser().getRole().name(),
                mentorProfile.getExpertise(),
                mentorProfile.getSpecialization(),
                mentorProfile.getYearsOfExperience(),
                mentorProfile.getQualifications(),
                mentorProfile.getAchievements(),
                mentorProfile.getMentorshipAvailable(),
                mentorProfile.getAvailabilityDetails(),
                mentorProfile.getCreatedAt(),
                mentorProfile.getUpdatedAt()
        );
    }
}
