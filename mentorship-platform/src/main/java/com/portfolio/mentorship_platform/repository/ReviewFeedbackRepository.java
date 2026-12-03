package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.ReviewFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewFeedbackRepository extends JpaRepository<ReviewFeedback, Long> {
    Optional<ReviewFeedback> findByReviewRequestId(Long reviewRequestId);
    List<ReviewFeedback> findAllByReviewRequestRequesterIdOrderByUpdatedAtDesc(Long requesterId);
    List<ReviewFeedback> findAllByMentorIdOrderByUpdatedAtDesc(Long mentorProfileId);
}
