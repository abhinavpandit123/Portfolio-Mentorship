package com.portfolio.mentorship_platform.dto;




import jakarta.validation.constraints.Size;

public record CreateProfileRequest(

        @Size(max = 2000, message = "Bio must be under 2000 characters")
        String bio,

        @Size(max = 1000, message = "Skills must be under 1000 characters")
        String skills,

        @Size(max = 2000, message = "Experience must be under 2000 characters")
        String experience,

        @Size(max = 1000, message = "Interests must be under 1000 characters")
        String creativeInterests

)
{

}

