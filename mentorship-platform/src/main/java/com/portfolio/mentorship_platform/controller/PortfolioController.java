package com.portfolio.mentorship_platform.controller;

import com.portfolio.mentorship_platform.dto.CreatePortfolioRequest;
import com.portfolio.mentorship_platform.dto.PortfolioResponse;
import com.portfolio.mentorship_platform.dto.UpdatePortfolioRequest;
import com.portfolio.mentorship_platform.service.PortfolioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolios")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PortfolioResponse createPortfolio(
            @AuthenticationPrincipal UserDetails user,
            @Valid @RequestBody CreatePortfolioRequest request) {
        return portfolioService.createPortfolio(user.getUsername(), request);
    }

    @GetMapping("/me")
    public List<PortfolioResponse> getMyPortfolios(
            @AuthenticationPrincipal UserDetails user) {
        return portfolioService.getMyPortfolios(user.getUsername());
    }

    @GetMapping("/{portfolioId}")
    public PortfolioResponse getPortfolioById(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId) {
        return portfolioService.getPortfolioById(user.getUsername(), portfolioId);
    }

    @PutMapping("/{portfolioId}")
    public PortfolioResponse updatePortfolio(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId,
            @Valid @RequestBody UpdatePortfolioRequest request) {
        return portfolioService.updatePortfolio(user.getUsername(), portfolioId, request);
    }

    @DeleteMapping("/{portfolioId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePortfolio(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable Long portfolioId) {
        portfolioService.deletePortfolio(user.getUsername(), portfolioId);
    }
}

