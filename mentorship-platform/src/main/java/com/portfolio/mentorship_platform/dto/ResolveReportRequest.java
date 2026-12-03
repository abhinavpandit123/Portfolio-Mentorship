package com.portfolio.mentorship_platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResolveReportRequest(

        @NotBlank(message = "Resolution action is required")
        String action,       // "RESOLVED" or "DISMISSED"

        @Size(max = 2000, message = "Admin notes must be under 2000 characters")
        String adminNotes

) {
}
