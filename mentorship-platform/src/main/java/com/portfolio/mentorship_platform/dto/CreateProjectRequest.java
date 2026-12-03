package com.portfolio.mentorship_platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(

        @NotBlank(message = "Project title is required")
        @Size(max = 150, message = "Project title must be at most 150 characters")
        String title,

        @Size(max = 5000, message = "Description must be under 5000 characters")
        String description,

        @Size(max = 1000, message = "Tools and skills must be under 1000 characters")
        String toolsAndSkills

) {
}

