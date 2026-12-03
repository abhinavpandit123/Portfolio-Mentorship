package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.MentorProfileRequest;
import com.portfolio.mentorship_platform.dto.MentorResponse;
import com.portfolio.mentorship_platform.entity.MentorProfile;
import com.portfolio.mentorship_platform.entity.Role;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.MentorProfileRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.MentorProfileService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class MentorProfileServiceImpl implements MentorProfileService {

    private final MentorProfileRepository mentorProfileRepository;
    private final UserRepository userRepository;

    public MentorProfileServiceImpl(MentorProfileRepository mentorProfileRepository,
                                    UserRepository userRepository) {
        this.mentorProfileRepository = mentorProfileRepository;
        this.userRepository = userRepository;
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private MentorProfile findOwnedProfile(User user) {
        return mentorProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Mentor profile not found"));
    }

    private void applyRequest(MentorProfile profile, MentorProfileRequest request) {
        profile.setExpertise(request.expertise());
        profile.setSpecialization(request.specialization());
        profile.setYearsOfExperience(request.yearsOfExperience() == null ? 0 : request.yearsOfExperience());
        profile.setQualifications(request.qualifications());
        profile.setAchievements(request.achievements());
        profile.setMentorshipAvailable(request.mentorshipAvailable());
        profile.setAvailabilityDetails(request.availabilityDetails());
    }

    @Override
    @Transactional
    public MentorResponse createMyMentorProfile(String email, MentorProfileRequest request) {
        User user = findUser(email);
        if (mentorProfileRepository.existsByUserId(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mentor profile already exists");
        }

        user.setRole(Role.MENTOR);
        MentorProfile profile = new MentorProfile(user);
        applyRequest(profile, request);
        return MentorResponse.from(mentorProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public MentorResponse getMyMentorProfile(String email) {
        return MentorResponse.from(findOwnedProfile(findUser(email)));
    }

    @Override
    @Transactional
    public MentorResponse updateMyMentorProfile(String email, MentorProfileRequest request) {
        User user = findUser(email);
        MentorProfile profile = findOwnedProfile(user);
        applyRequest(profile, request);
        return MentorResponse.from(mentorProfileRepository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorResponse> listMentors() {
        return mentorProfileRepository.findByUserRole(Role.MENTOR).stream()
                .map(MentorResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorResponse> searchMentors(String query) {
        if (query == null || query.isBlank()) {
            return listMentors();
        }
        return mentorProfileRepository.searchMentors(Role.MENTOR, query.trim()).stream()
                .map(MentorResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MentorResponse> filterMentors(String expertise, Integer minExperience, Integer maxExperience) {
        if (minExperience != null && minExperience < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum experience cannot be negative");
        }
        if (maxExperience != null && maxExperience < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum experience cannot be negative");
        }
        if (minExperience != null && maxExperience != null && minExperience > maxExperience) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum experience cannot be greater than maximum experience");
        }
        String normalizedExpertise = expertise == null || expertise.isBlank() ? null : expertise.trim();
        return mentorProfileRepository.filterMentors(
                        Role.MENTOR, normalizedExpertise, minExperience, maxExperience).stream()
                .map(MentorResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MentorResponse getMentor(Long mentorProfileId) {
        MentorProfile profile = mentorProfileRepository.findById(mentorProfileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mentor not found"));
        if (profile.getUser().getRole() != Role.MENTOR) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Mentor not found");
        }
        return MentorResponse.from(profile);
    }
}
