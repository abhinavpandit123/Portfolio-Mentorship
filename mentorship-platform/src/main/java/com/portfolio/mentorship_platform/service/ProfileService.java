package com.portfolio.mentorship_platform.service;
import com.portfolio.mentorship_platform.dto.CreateProfileRequest;
import com.portfolio.mentorship_platform.dto.UpdateProfileRequest;
import com.portfolio.mentorship_platform.dto.ProfileResponse;

public interface ProfileService {

    ProfileResponse createProfile(
            String email,
            CreateProfileRequest request
    );

    ProfileResponse getMyProfile(String email);

    ProfileResponse updateMyProfile(
            String email,
            UpdateProfileRequest request
    );
}

