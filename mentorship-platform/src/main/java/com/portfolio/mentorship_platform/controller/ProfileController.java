package com.portfolio.mentorship_platform.controller;
import com.portfolio.mentorship_platform.dto.CreateProfileRequest;
import com.portfolio.mentorship_platform.dto.UpdateProfileRequest;
import com.portfolio.mentorship_platform.dto.ProfileResponse;
import com.portfolio.mentorship_platform.service.ProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse createProfile(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody CreateProfileRequest request) {

        return profileService.createProfile(
                user.getUsername(),
                request
        );
    }

    @GetMapping("/me")
    public ProfileResponse getMyProfile(
            @AuthenticationPrincipal UserDetails user) {

        return profileService.getMyProfile(user.getUsername());
    }

    @PutMapping("/me")
    public ProfileResponse updateMyProfile(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody UpdateProfileRequest request) {

        return profileService.updateMyProfile(
                user.getUsername(),
                request
        );
    }
}

