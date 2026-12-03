package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.*;
import org.springframework.data.domain.Page;

public interface AdminService {

    // ---- Users ----
    Page<UserResponse> listAllUsers(int page, int size, String role);

    UserResponse getUserById(Long userId);

    UserResponse updateUserRole(Long userId, UpdateUserRoleRequest request);

    UserResponse suspendUser(Long userId, UpdateUserStatusRequest request);

    void deleteUser(Long userId);

    // ---- Portfolios ----
    Page<PortfolioResponse> listAllPortfolios(int page, int size);

    void deletePortfolioAsAdmin(Long portfolioId);

    // ---- Reviews ----
    Page<ReviewRequestResponse> listAllReviewRequests(int page, int size, String status);

    // ---- Reports ----
    ReportResponse getReportById(Long reportId);

    Page<ReportResponse> listAllReports(int page, int size, String status);

    ReportResponse resolveReport(Long reportId, String adminEmail, ResolveReportRequest request);

    // ---- Stats ----
    PlatformStatsResponse getPlatformStats();
}
