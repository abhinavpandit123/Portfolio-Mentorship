package com.portfolio.mentorship_platform.repository;

import com.portfolio.mentorship_platform.entity.Report;
import com.portfolio.mentorship_platform.entity.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {

    Page<Report> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Report> findAllByStatusOrderByCreatedAtDesc(ReportStatus status, Pageable pageable);

    Page<Report> findAllByReporterIdOrderByCreatedAtDesc(Long reporterId, Pageable pageable);

    long countByStatus(ReportStatus status);
}
