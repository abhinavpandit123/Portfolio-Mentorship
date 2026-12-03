package com.portfolio.mentorship_platform.mapper;

import com.portfolio.mentorship_platform.dto.PortfolioResponse;
import com.portfolio.mentorship_platform.entity.Portfolio;

public class PortfolioMapper {

    private PortfolioMapper() {
    }

    public static PortfolioResponse toResponse(Portfolio portfolio) {
        return new PortfolioResponse(
                portfolio.getId(),
                portfolio.getUser().getId(),
                portfolio.getUser().getName(),
                portfolio.getUser().getEmail(),
                portfolio.getTitle(),
                portfolio.getDescription(),
                portfolio.getCategory(),
                portfolio.getCreatedAt(),
                portfolio.getUpdatedAt()
        );
    }
}

