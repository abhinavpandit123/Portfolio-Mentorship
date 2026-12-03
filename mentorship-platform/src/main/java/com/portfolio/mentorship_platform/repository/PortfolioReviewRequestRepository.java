package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.PortfolioReviewRequest;
import com.portfolio.mentorship_platform.entity.ReviewStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PortfolioReviewRequestRepository extends JpaRepository<PortfolioReviewRequest, Long> {
    List<PortfolioReviewRequest> findAllByRequesterIdOrderByUpdatedAtDesc(Long requesterId);
    List<PortfolioReviewRequest> findAllByMentorIdOrderByUpdatedAtDesc(Long mentorProfileId);
    List<PortfolioReviewRequest> findAllByRequesterIdAndStatusOrderByUpdatedAtDesc(
            Long requesterId, ReviewStatus status);
    List<PortfolioReviewRequest> findAllByMentorIdAndStatusOrderByUpdatedAtDesc(
            Long mentorProfileId, ReviewStatus status);
    boolean existsByPortfolioIdAndMentorIdAndStatusIn(
            Long portfolioId, Long mentorProfileId,
            java.util.Collection<ReviewStatus> statuses);
}
