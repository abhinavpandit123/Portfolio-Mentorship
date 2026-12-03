package com.portfolio.mentorship_platform.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mentor_profiles", uniqueConstraints = @UniqueConstraint(
        name = "uk_mentor_profiles_user_id",
        columnNames = "user_id"))
public class MentorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(columnDefinition = "TEXT")
    private String expertise;

    @Column(columnDefinition = "TEXT")
    private String specialization;

    @Column(nullable = false)
    private Integer yearsOfExperience;

    @Column(columnDefinition = "TEXT")
    private String qualifications;

    @Column(columnDefinition = "TEXT")
    private String achievements;

    @Column(nullable = false)
    private Boolean mentorshipAvailable = false;

    @Column(columnDefinition = "TEXT")
    private String availabilityDetails;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    protected MentorProfile() {
    }

    public MentorProfile(User user) {
        this.user = user;
        this.yearsOfExperience = 0;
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
    public User getUser() { return user; }
    public String getExpertise() { return expertise; }
    public void setExpertise(String expertise) { this.expertise = expertise; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public String getQualifications() { return qualifications; }
    public void setQualifications(String qualifications) { this.qualifications = qualifications; }
    public String getAchievements() { return achievements; }
    public void setAchievements(String achievements) { this.achievements = achievements; }
    public Boolean getMentorshipAvailable() { return mentorshipAvailable; }
    public void setMentorshipAvailable(Boolean mentorshipAvailable) {
        this.mentorshipAvailable = mentorshipAvailable != null ? mentorshipAvailable : false;
    }
    public String getAvailabilityDetails() { return availabilityDetails; }
    public void setAvailabilityDetails(String availabilityDetails) { this.availabilityDetails = availabilityDetails; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
