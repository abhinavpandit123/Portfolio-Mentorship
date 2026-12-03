package com.portfolio.mentorship_platform.service.impl;

import com.portfolio.mentorship_platform.dto.CreatePortfolioRequest;
import com.portfolio.mentorship_platform.dto.PortfolioResponse;
import com.portfolio.mentorship_platform.dto.UpdatePortfolioRequest;
import com.portfolio.mentorship_platform.entity.Portfolio;
import com.portfolio.mentorship_platform.entity.PortfolioFile;
import com.portfolio.mentorship_platform.entity.User;
import com.portfolio.mentorship_platform.mapper.PortfolioMapper;
import com.portfolio.mentorship_platform.repository.PortfolioRepository;
import com.portfolio.mentorship_platform.service.PortfolioFileService;
import com.portfolio.mentorship_platform.service.PortfolioService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PortfolioServiceImpl implements PortfolioService {

    private final PortfolioRepository portfolioRepository;
    private final PortfolioAccessHelper accessHelper;
    private final PortfolioFileService portfolioFileService;

    public PortfolioServiceImpl(
            PortfolioRepository portfolioRepository,
            PortfolioAccessHelper accessHelper,
            PortfolioFileService portfolioFileService) {
        this.portfolioRepository = portfolioRepository;
        this.accessHelper = accessHelper;
        this.portfolioFileService = portfolioFileService;
    }

    @Override
    @Transactional
    public PortfolioResponse createPortfolio(String email, CreatePortfolioRequest request) {
        User user = accessHelper.findUserByEmail(email);

        Portfolio portfolio = new Portfolio(
                user,
                request.title().trim(),
                request.description(),
                request.category().trim()
        );

        Portfolio saved = portfolioRepository.save(portfolio);
        return PortfolioMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PortfolioResponse> getMyPortfolios(String email) {
        User user = accessHelper.findUserByEmail(email);

        return portfolioRepository.findAllByUserIdOrderByUpdatedAtDesc(user.getId())
                .stream()
                .map(PortfolioMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PortfolioResponse getPortfolioById(String email, Long portfolioId) {
        accessHelper.findUserByEmail(email);
        Portfolio portfolio = accessHelper.findPortfolioById(portfolioId);
        return PortfolioMapper.toResponse(portfolio);
    }

    @Override
    @Transactional
    public PortfolioResponse updatePortfolio(String email, Long portfolioId, UpdatePortfolioRequest request) {
        Portfolio portfolio = accessHelper.findOwnedPortfolio(email, portfolioId);

        portfolio.setTitle(request.title().trim());
        portfolio.setDescription(request.description());
        portfolio.setCategory(request.category().trim());

        Portfolio updated = portfolioRepository.save(portfolio);
        return PortfolioMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deletePortfolio(String email, Long portfolioId) {
        Portfolio portfolio = accessHelper.findOwnedPortfolio(email, portfolioId);
        List<PortfolioFile> files = List.copyOf(portfolio.getFiles());

        portfolioRepository.delete(portfolio);
        portfolioFileService.deletePhysicalFiles(files);
    }
}

