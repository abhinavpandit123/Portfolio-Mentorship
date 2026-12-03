package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.PortfolioProject;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PortfolioProjectRepository extends JpaRepository<PortfolioProject, Long> {

    List<PortfolioProject> findAllByPortfolioIdOrderByCreatedAtDesc(Long portfolioId);

    Optional<PortfolioProject> findByIdAndPortfolioId(Long id, Long portfolioId);
}

