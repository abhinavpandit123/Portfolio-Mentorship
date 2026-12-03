package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.*;
import com.portfolio.mentorship_platform.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // ========== Users ==========

    @GetMapping("/users")
    public Page<UserResponse> listAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String role) {
        return adminService.listAllUsers(page, size, role);
    }

    @GetMapping("/users/{userId}")
    public UserResponse getUserById(@PathVariable Long userId) {
        return adminService.getUserById(userId);
    }

    @PatchMapping("/users/{userId}/role")
    public UserResponse updateUserRole(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        return adminService.updateUserRole(userId, request);
    }

    @PatchMapping("/users/{userId}/status")
    public UserResponse updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        return adminService.suspendUser(userId, request);
    }

    @DeleteMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
    }

    // ========== Portfolios ==========

    @GetMapping("/portfolios")
    public Page<PortfolioResponse> listAllPortfolios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return adminService.listAllPortfolios(page, size);
    }

    @DeleteMapping("/portfolios/{portfolioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePortfolio(@PathVariable Long portfolioId) {
        adminService.deletePortfolioAsAdmin(portfolioId);
    }

    // ========== Review Requests ==========

    @GetMapping("/reviews")
    public Page<ReviewRequestResponse> listAllReviewRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return adminService.listAllReviewRequests(page, size, status);
    }

    // ========== Reports ==========

    @GetMapping("/reports")
    public Page<ReportResponse> listAllReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {
        return adminService.listAllReports(page, size, status);
    }

    @GetMapping("/reports/{reportId}")
    public ReportResponse getReport(@PathVariable Long reportId) {
        return adminService.getReportById(reportId);
    }

    @PatchMapping("/reports/{reportId}/resolve")
    public ReportResponse resolveReport(
            @PathVariable Long reportId,
            @AuthenticationPrincipal UserDetails admin,
            @Valid @RequestBody ResolveReportRequest request) {
        return adminService.resolveReport(reportId, admin.getUsername(), request);
    }

    // ========== Stats ==========

    @GetMapping("/stats")
    public PlatformStatsResponse getPlatformStats() {
        return adminService.getPlatformStats();
    }
}
