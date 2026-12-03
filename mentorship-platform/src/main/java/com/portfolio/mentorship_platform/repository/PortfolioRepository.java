package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    List<Portfolio> findAllByUserIdOrderByUpdatedAtDesc(Long userId);

    Page<Portfolio> findAllByOrderByUpdatedAtDesc(Pageable pageable);
}

