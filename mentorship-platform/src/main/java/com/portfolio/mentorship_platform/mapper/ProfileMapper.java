package com.portfolio.mentorship_platform.mapper;




import com.portfolio.mentorship_platform.dto.ProfileResponse;
import com.portfolio.mentorship_platform.entity.Profile;

public class ProfileMapper {

    private ProfileMapper() {
    }

    public static ProfileResponse toResponse(Profile profile) {

        return new ProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getUser().getName(),
                profile.getUser().getEmail(),
                profile.getUser().getRole().name(),
                profile.getBio(),
                profile.getSkills(),
                profile.getExperience(),
                profile.getCreativeInterests(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}

