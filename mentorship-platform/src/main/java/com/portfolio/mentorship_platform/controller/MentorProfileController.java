package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.MentorProfileRequest;
import com.portfolio.mentorship_platform.dto.MentorResponse;
import com.portfolio.mentorship_platform.service.MentorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mentors")
public class MentorProfileController {

    private final MentorProfileService mentorProfileService;

    public MentorProfileController(MentorProfileService mentorProfileService) {
        this.mentorProfileService = mentorProfileService;
    }

    @PostMapping({"/profile", ""})
    @ResponseStatus(HttpStatus.CREATED)
    public MentorResponse createMyProfile(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody MentorProfileRequest request) {
        return mentorProfileService.createMyMentorProfile(user.getUsername(), request);
    }

    @GetMapping({"/profile/me", "/me"})
    public MentorResponse getMyProfile(@AuthenticationPrincipal UserDetails user) {
        return mentorProfileService.getMyMentorProfile(user.getUsername());
    }

    @PutMapping({"/profile/me", "/me"})
    public MentorResponse updateMyProfile(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody MentorProfileRequest request) {
        return mentorProfileService.updateMyMentorProfile(user.getUsername(), request);
    }

    @GetMapping
    public List<MentorResponse> listMentors() {
        return mentorProfileService.listMentors();
    }

    @GetMapping("/search")
    public List<MentorResponse> searchMentors(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String query) {
        String selected = q != null ? q : (search != null ? search : query);
        return mentorProfileService.searchMentors(selected);
    }

    @GetMapping("/filter")
    public List<MentorResponse> filterMentors(
            @RequestParam(required = false) String expertise,
            @RequestParam(required = false) Integer minExperience,
            @RequestParam(required = false) Integer maxExperience,
            @RequestParam(required = false) Integer experience) {
        Integer minimum = minExperience != null ? minExperience : experience;
        return mentorProfileService.filterMentors(expertise, minimum, maxExperience);
    }

    @GetMapping("/{mentorProfileId}")
    public MentorResponse getMentor(@PathVariable Long mentorProfileId) {
        return mentorProfileService.getMentor(mentorProfileId);
    }
}
