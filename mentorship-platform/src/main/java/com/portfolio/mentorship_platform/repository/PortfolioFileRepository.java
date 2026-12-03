package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.PortfolioFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PortfolioFileRepository extends JpaRepository<PortfolioFile, Long> {

    List<PortfolioFile> findAllByPortfolioIdOrderByUploadedAtDesc(Long portfolioId);

    List<PortfolioFile> findAllByProjectIdOrderByUploadedAtDesc(Long projectId);

    Optional<PortfolioFile> findByIdAndPortfolioId(Long id, Long portfolioId);
}

