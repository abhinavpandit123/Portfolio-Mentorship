package com.portfolio.mentorship_platform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record MentorProfileRequest(
        @Size(max = 1000, message = "Expertise must be at most 1000 characters")
        String expertise,

        @Size(max = 1000, message = "Specialization must be at most 1000 characters")
        String specialization,

        @Min(value = 0, message = "Years of experience cannot be negative")
        Integer yearsOfExperience,

        @Size(max = 2000, message = "Qualifications must be at most 2000 characters")
        String qualifications,

        @Size(max = 2000, message = "Achievements must be at most 2000 characters")
        String achievements,

        Boolean mentorshipAvailable,

        @Size(max = 1000, message = "Availability details must be at most 1000 characters")
        String availabilityDetails
) {
}
