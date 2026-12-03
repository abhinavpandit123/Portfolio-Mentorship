package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.CreateReportRequest;
import com.portfolio.mentorship_platform.dto.ReportResponse;
import com.portfolio.mentorship_platform.entity.Report;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.ReportRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import com.portfolio.mentorship_platform.service.ReportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    public ReportServiceImpl(ReportRepository reportRepository, UserRepository userRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public ReportResponse fileReport(String reporterEmail, CreateReportRequest request) {
        User reporter = findUser(reporterEmail);

        User reportedUser = null;
        if (request.reportedUserId() != null) {
            reportedUser = userRepository.findById(request.reportedUserId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Reported user not found"));

            if (reporter.getId().equals(reportedUser.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "You cannot report yourself");
            }
        }

        Report report = new Report(reporter, reportedUser, request.subject(), request.description());
        return ReportResponse.from(reportRepository.save(report));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> getMyReports(String email, int page, int size) {
        User user = findUser(email);
        return reportRepository
                .findAllByReporterIdOrderByCreatedAtDesc(user.getId(), PageRequest.of(page, size))
                .map(ReportResponse::from);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
