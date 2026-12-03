package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.MentorProfileRequest;
import com.portfolio.mentorship_platform.dto.MentorResponse;
import com.portfolio.mentorship_platform.entity.MentorProfile;
import com.portfolio.mentorship_platform.entity.Role;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.MentorProfileRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MentorProfileServiceImplTest {

    @Mock
    private MentorProfileRepository mentorProfileRepository;

    @Mock
    private UserRepository userRepository;

    private MentorProfileServiceImpl mentorProfileService;
    private User mentor;

    @BeforeEach
    void setUp() {
        mentorProfileService = new MentorProfileServiceImpl(mentorProfileRepository, userRepository);
        mentor = new User("Alice", "alice@example.com", "hashed-pw");
        ReflectionTestUtils.setField(mentor, "id", 1L);
    }

    @Test
    void createMentorProfile_promotesUserAndReturnsMentorDetails() {
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(mentor));
        when(mentorProfileRepository.existsByUserId(1L)).thenReturn(false);
        when(mentorProfileRepository.save(any(MentorProfile.class))).thenAnswer(invocation -> {
            MentorProfile profile = invocation.getArgument(0);
            ReflectionTestUtils.setField(profile, "id", 10L);
            ReflectionTestUtils.setField(profile, "createdAt", java.time.LocalDateTime.now());
            ReflectionTestUtils.setField(profile, "updatedAt", java.time.LocalDateTime.now());
            return profile;
        });

        MentorResponse response = mentorProfileService.createMyMentorProfile(
                "alice@example.com",
                new MentorProfileRequest(
                        "Java", "Backend", 8,
                        "M.Sc. Computer Science", "Conference speaker",
                        true, "Weekends"));

        assertEquals(10L, response.mentorProfileId());
        assertEquals("MENTOR", response.role());
        assertEquals(Role.MENTOR, mentor.getRole());
        assertEquals(8, response.yearsOfExperience());
        assertTrue(response.mentorshipAvailable());
    }
}
