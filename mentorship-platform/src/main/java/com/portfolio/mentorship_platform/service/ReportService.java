package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.CreateReportRequest;
import com.portfolio.mentorship_platform.dto.ReportResponse;
import org.springframework.data.domain.Page;

public interface ReportService {

    ReportResponse fileReport(String reporterEmail, CreateReportRequest request);

    Page<ReportResponse> getMyReports(String email, int page, int size);
}
