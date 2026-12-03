package com.portfolio.mentorship_platform.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "portfolio_files")
public class PortfolioFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "portfolio_id", nullable = false)
    private Portfolio portfolio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private PortfolioProject project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by_user_id", nullable = false)
    private User uploadedBy;

    @Column(nullable = false, length = 255)
    private String originalFilename;

    @Column(nullable = false, length = 255, unique = true)
    private String storedFilename;

    @Column(nullable = false, length = 500)
    private String storagePath;

    @Column(nullable = false, length = 120)
    private String contentType;

    @Column(nullable = false)
    private long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FileCategory fileCategory;

    @Column(nullable = false, updatable = false)
    private LocalDateTime uploadedAt;

    protected PortfolioFile() {
    }

    public PortfolioFile(
            Portfolio portfolio,
            PortfolioProject project,
            User uploadedBy,
            String originalFilename,
            String storedFilename,
            String storagePath,
            String contentType,
            long fileSize,
            FileCategory fileCategory) {
        this.portfolio = portfolio;
        this.project = project;
        this.uploadedBy = uploadedBy;
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.storagePath = storagePath;
        this.contentType = contentType;
        this.fileSize = fileSize;
        this.fileCategory = fileCategory;
    }

    @PrePersist
    protected void onUpload() {
        uploadedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public PortfolioProject getProject() {
        return project;
    }

    public void setProject(PortfolioProject project) {
        this.project = project;
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getStoredFilename() {
        return storedFilename;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public String getContentType() {
        return contentType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public FileCategory getFileCategory() {
        return fileCategory;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
}

