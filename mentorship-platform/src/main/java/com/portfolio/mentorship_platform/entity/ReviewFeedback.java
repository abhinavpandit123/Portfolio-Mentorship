package com.portfolio.mentorship_platform.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "review_feedback")
public class ReviewFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "review_request_id", nullable = false, unique = true)
    private PortfolioReviewRequest reviewRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mentor_profile_id", nullable = false)
    private MentorProfile mentor;

    @Column(nullable = false)
    private Integer rating;

    @Column(columnDefinition = "TEXT")
    private String writtenFeedback;

    @ElementCollection
    @CollectionTable(
            name = "review_category_ratings",
            joinColumns = @JoinColumn(name = "feedback_id"))
    @MapKeyColumn(name = "category")
    @Column(name = "rating", nullable = false)
    private Map<String, Integer> categoryRatings = new HashMap<>();

    @Column(columnDefinition = "TEXT")
    private String strengths;

    @Column(columnDefinition = "TEXT")
    private String weaknesses;

    @Column(columnDefinition = "TEXT")
    private String improvementSuggestions;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected ReviewFeedback() {
    }

    public ReviewFeedback(PortfolioReviewRequest reviewRequest, MentorProfile mentor,
                          Integer rating, String writtenFeedback,
                          Map<String, Integer> categoryRatings,
                          String strengths, String weaknesses,
                          String improvementSuggestions) {
        this.reviewRequest = reviewRequest;
        this.mentor = mentor;
        this.rating = rating;
        this.writtenFeedback = writtenFeedback;
        if (categoryRatings != null) {
            this.categoryRatings = new HashMap<>(categoryRatings);
        }
        this.strengths = strengths;
        this.weaknesses = weaknesses;
        this.improvementSuggestions = improvementSuggestions;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public PortfolioReviewRequest getReviewRequest() { return reviewRequest; }
    public MentorProfile getMentor() { return mentor; }
    public Integer getRating() { return rating; }
    public String getWrittenFeedback() { return writtenFeedback; }
    public Map<String, Integer> getCategoryRatings() { return categoryRatings; }
    public String getStrengths() { return strengths; }
    public String getWeaknesses() { return weaknesses; }
    public String getImprovementSuggestions() { return improvementSuggestions; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
