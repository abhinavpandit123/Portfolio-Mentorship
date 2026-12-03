package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.MentorProfileRequest;
import com.portfolio.mentorship_platform.dto.MentorResponse;

import java.util.List;

public interface MentorProfileService {
    MentorResponse createMyMentorProfile(String email, MentorProfileRequest request);
    MentorResponse getMyMentorProfile(String email);
    MentorResponse updateMyMentorProfile(String email, MentorProfileRequest request);
    List<MentorResponse> listMentors();
    List<MentorResponse> searchMentors(String query);
    List<MentorResponse> filterMentors(String expertise, Integer minExperience, Integer maxExperience);
    MentorResponse getMentor(Long mentorProfileId);
}
