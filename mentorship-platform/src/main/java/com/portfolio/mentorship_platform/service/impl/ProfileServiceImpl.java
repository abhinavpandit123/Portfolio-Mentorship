package com.portfolio.mentorship_platform.service.impl;




import com.portfolio.mentorship_platform.dto.CreateProfileRequest;
import com.portfolio.mentorship_platform.dto.UpdateProfileRequest;
import com.portfolio.mentorship_platform.dto.ProfileResponse;

import com.portfolio.mentorship_platform.entity.Profile;
import com.portfolio.mentorship_platform.entity.User;

import com.portfolio.mentorship_platform.mapper.ProfileMapper;
import com.portfolio.mentorship_platform.repository.ProfileRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.ProfileService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileServiceImpl(
            ProfileRepository profileRepository,
            UserRepository userRepository) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );
    }

    @Override
    @Transactional
    public ProfileResponse createProfile(
            String email,
            CreateProfileRequest request) {

        User user = findUser(email);

        if (profileRepository.existsByUserId(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Profile already exists"
            );
        }

        Profile profile = new Profile(user);

        profile.setBio(request.bio());
        profile.setSkills(request.skills());
        profile.setExperience(request.experience());
        profile.setCreativeInterests(request.creativeInterests());

        Profile savedProfile = profileRepository.save(profile);

        return ProfileMapper.toResponse(savedProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(String email) {

        User user = findUser(email);

        Profile profile = profileRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Profile not found. Please create your profile first."
                        )
                );

        return ProfileMapper.toResponse(profile);
    }

    @Override
    @Transactional
    public ProfileResponse updateMyProfile(
            String email,
            UpdateProfileRequest request) {

        User user = findUser(email);

        Profile profile = profileRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Profile not found"
                        )
                );

        profile.setBio(request.bio());
        profile.setSkills(request.skills());
        profile.setExperience(request.experience());
        profile.setCreativeInterests(request.creativeInterests());

        Profile updatedProfile = profileRepository.save(profile);

        return ProfileMapper.toResponse(updatedProfile);
    }
}

