package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.*;
import com.portfolio.mentorship_platform.entity.*;
import com.portfolio.mentorship_platform.mapper.PortfolioMapper;
import com.portfolio.mentorship_platform.repository.*;
import com.portfolio.mentorship_platform.service.AdminService;
import com.portfolio.mentorship_platform.service.NotificationService;
import com.portfolio.mentorship_platform.service.PortfolioFileService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;
    private final PortfolioReviewRequestRepository reviewRequestRepository;
    private final ReviewFeedbackRepository feedbackRepository;
    private final ReportRepository reportRepository;
    private final PortfolioFileService portfolioFileService;
    private final NotificationService notificationService;

    public AdminServiceImpl(
            UserRepository userRepository,
            PortfolioRepository portfolioRepository,
            PortfolioReviewRequestRepository reviewRequestRepository,
            ReviewFeedbackRepository feedbackRepository,
            ReportRepository reportRepository,
            PortfolioFileService portfolioFileService,
            NotificationService notificationService) {
        this.userRepository = userRepository;
        this.portfolioRepository = portfolioRepository;
        this.reviewRequestRepository = reviewRequestRepository;
        this.feedbackRepository = feedbackRepository;
        this.reportRepository = reportRepository;
        this.portfolioFileService = portfolioFileService;
        this.notificationService = notificationService;
    }

    // ---- Users ----

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> listAllUsers(int page, int size, String role) {
        Pageable pageable = PageRequest.of(page, size);
        Page<User> users;
        if (role != null && !role.isBlank()) {
            Role r = parseRole(role);
            users = userRepository.findAll(pageable);
            // filter via stream since Page filtering needs Specification — keep simple
            List<User> filtered = users.getContent().stream()
                    .filter(u -> u.getRole() == r).toList();
            // Return as page (approximate — full Specification would need JpaSpecificationExecutor)
            return new org.springframework.data.domain.PageImpl<>(
                    filtered.stream().map(this::toUserResponse).toList(),
                    pageable,
                    users.getTotalElements()
            );
        }
        return userRepository.findAll(pageable).map(this::toUserResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        return toUserResponse(findUser(userId));
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Long userId, UpdateUserRoleRequest request) {
        User user = findUser(userId);
        Role newRole = parseRole(request.role());
        user.setRole(newRole);
        User saved = userRepository.save(user);

        notificationService.send(
                saved,
                NotificationType.ACCOUNT_STATUS_CHANGED,
                "Your role has been updated",
                "An administrator updated your role to " + newRole.name() + ".",
                null
        );

        return toUserResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse suspendUser(Long userId, UpdateUserStatusRequest request) {
        User user = findUser(userId);
        String status = request.status().trim().toUpperCase(java.util.Locale.ROOT);
        if (!status.equals("ACTIVE") && !status.equals("SUSPENDED")
                && !status.equals("DEACTIVATED")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Status must be ACTIVE, SUSPENDED, or DEACTIVATED");
        }
        user.setEnabled(status.equals("ACTIVE"));
        User saved = userRepository.save(user);

        notificationService.send(
                saved,
                NotificationType.ACCOUNT_STATUS_CHANGED,
                "Your account status has changed",
                "An administrator changed your account status to " + request.status() + ".",
                null
        );

        return toUserResponse(saved);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = findUser(userId);
        userRepository.delete(user);
    }

    // ---- Portfolios ----

    @Override
    @Transactional(readOnly = true)
    public Page<PortfolioResponse> listAllPortfolios(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return portfolioRepository.findAllByOrderByUpdatedAtDesc(pageable)
                .map(PortfolioMapper::toResponse);
    }

    @Override
    @Transactional
    public void deletePortfolioAsAdmin(Long portfolioId) {
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Portfolio not found"));
        List<PortfolioFile> files = List.copyOf(portfolio.getFiles());
        portfolioRepository.delete(portfolio);
        portfolioFileService.deletePhysicalFiles(files);
    }

    // ---- Reviews ----

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewRequestResponse> listAllReviewRequests(int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PortfolioReviewRequest> requests;
        if (status != null && !status.isBlank()) {
            ReviewStatus rs = parseReviewStatus(status);
            requests = reviewRequestRepository.findAll(pageable);
            List<PortfolioReviewRequest> filtered = requests.getContent().stream()
                    .filter(r -> r.getStatus() == rs).toList();
            return new org.springframework.data.domain.PageImpl<>(
                    filtered.stream().map(ReviewRequestResponse::from).toList(),
                    pageable,
                    requests.getTotalElements()
            );
        }
        return reviewRequestRepository.findAll(pageable).map(ReviewRequestResponse::from);
    }

    // ---- Reports ----

    @Override
    @Transactional(readOnly = true)
    public ReportResponse getReportById(Long reportId) {
        return ReportResponse.from(findReport(reportId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReportResponse> listAllReports(int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size);
        if (status != null && !status.isBlank()) {
            ReportStatus rs = parseReportStatus(status);
            return reportRepository.findAllByStatusOrderByCreatedAtDesc(rs, pageable).map(ReportResponse::from);
        }
        return reportRepository.findAllByOrderByCreatedAtDesc(pageable).map(ReportResponse::from);
    }

    @Override
    @Transactional
    public ReportResponse resolveReport(Long reportId, String adminEmail, ResolveReportRequest request) {
        Report report = findReport(reportId);
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Admin not found"));

        ReportStatus newStatus = parseReportStatus(request.action());
        if (newStatus != ReportStatus.RESOLVED && newStatus != ReportStatus.DISMISSED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Action must be RESOLVED or DISMISSED");
        }

        report.setStatus(newStatus);
        report.setAdminNotes(request.adminNotes());
        report.setResolvedBy(admin);
        Report saved = reportRepository.save(report);

        // Notify reporter
        notificationService.send(
                saved.getReporter(),
                NotificationType.REPORT_RESOLVED,
                "Your report has been " + newStatus.name().toLowerCase(),
                "Your report about \"" + saved.getSubject() + "\" was " + newStatus.name().toLowerCase() + ".",
                saved.getId()
        );

        return ReportResponse.from(saved);
    }

    // ---- Stats ----

    @Override
    @Transactional(readOnly = true)
    public PlatformStatsResponse getPlatformStats() {
        long totalUsers = userRepository.count();
        long totalMentors = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.MENTOR).count();
        long totalAdmins = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN).count();
        long totalPortfolios = portfolioRepository.count();
        long totalReviewRequests = reviewRequestRepository.count();
        long pendingReviews = reviewRequestRepository.findAll().stream()
                .filter(r -> r.getStatus() == ReviewStatus.PENDING).count();
        long totalFeedbacks = feedbackRepository.count();
        long openReports = reportRepository.countByStatus(ReportStatus.OPEN);

        Map<String, Long> reviewsByStatus = reviewRequestRepository.findAll().stream()
                .collect(Collectors.groupingBy(r -> r.getStatus().name(), Collectors.counting()));

        return new PlatformStatsResponse(
                totalUsers, totalMentors, totalAdmins,
                totalPortfolios, totalReviewRequests, pendingReviews,
                totalFeedbacks, openReports, reviewsByStatus
        );
    }

    // ---- Helpers ----

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Report findReport(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found"));
    }

    private Role parseRole(String role) {
        try {
            return Role.valueOf(role.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid role: " + role + ". Allowed: USER, MENTOR, ADMIN");
        }
    }

    private ReviewStatus parseReviewStatus(String status) {
        try {
            return ReviewStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid review status: " + status);
        }
    }

    private ReportStatus parseReportStatus(String status) {
        try {
            return ReportStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report status: " + status);
        }
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.from(user);
    }
}
