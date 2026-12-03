package com.portfolio.mentorship_platform.service;

import com.portfolio.mentorship_platform.dto.CreatePortfolioRequest;
import com.portfolio.mentorship_platform.dto.PortfolioResponse;
import com.portfolio.mentorship_platform.dto.UpdatePortfolioRequest;

import java.util.List;

public interface PortfolioService {

    PortfolioResponse createPortfolio(String email, CreatePortfolioRequest request);

    List<PortfolioResponse> getMyPortfolios(String email);

    PortfolioResponse getPortfolioById(String email, Long portfolioId);

    PortfolioResponse updatePortfolio(String email, Long portfolioId, UpdatePortfolioRequest request);

    void deletePortfolio(String email, Long portfolioId);
}

