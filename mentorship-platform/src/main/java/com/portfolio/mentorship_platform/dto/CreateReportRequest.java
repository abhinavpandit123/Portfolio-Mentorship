package com.portfolio.mentorship_platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateReportRequest(

        Long reportedUserId,

        @NotBlank(message = "Subject is required")
        @Size(max = 100, message = "Subject must be at most 100 characters")
        String subject,

        @NotBlank(message = "Description is required")
        @Size(max = 3000, message = "Description must be under 3000 characters")
        String description

) {
}
