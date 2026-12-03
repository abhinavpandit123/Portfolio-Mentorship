package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.entity.Portfolio;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.repository.PortfolioRepository;
import com.portfolio.mentorship_platform.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PortfolioAccessHelper {

    private final UserRepository userRepository;
    private final PortfolioRepository portfolioRepository;

    public PortfolioAccessHelper(
            UserRepository userRepository,
            PortfolioRepository portfolioRepository) {
        this.userRepository = userRepository;
        this.portfolioRepository = portfolioRepository;
    }

    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    public Portfolio findPortfolioById(Long portfolioId) {
        return portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Portfolio not found"
                ));
    }

    public Portfolio findOwnedPortfolio(String email, Long portfolioId) {
        User user = findUserByEmail(email);
        Portfolio portfolio = findPortfolioById(portfolioId);

        if (!portfolio.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to modify this portfolio"
            );
        }

        return portfolio;
    }
}

