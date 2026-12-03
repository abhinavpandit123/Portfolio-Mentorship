package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.CreateReportRequest;
import com.portfolio.mentorship_platform.dto.ReportResponse;
import com.portfolio.mentorship_platform.service.ReportService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse fileReport(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody CreateReportRequest request) {
        return reportService.fileReport(user.getUsername(), request);
    }

    @GetMapping("/me")
    public Page<ReportResponse> getMyReports(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return reportService.getMyReports(user.getUsername(), page, size);
    }
}
