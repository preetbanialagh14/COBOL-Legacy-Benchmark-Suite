package com.portfolio.inquiry.service;

import com.portfolio.inquiry.exception.PortfolioNotFoundException;
import com.portfolio.inquiry.model.dto.PortfolioResponse;
import com.portfolio.inquiry.repository.PortfolioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Thin service used by the "get portfolio master" endpoint.
 */
@Service
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;

    public PortfolioService(PortfolioRepository portfolioRepository) {
        this.portfolioRepository = portfolioRepository;
    }

    @Transactional(readOnly = true)
    public PortfolioResponse getPortfolio(String portfolioId) {
        return portfolioRepository.findById(portfolioId)
                .map(PortfolioResponse::from)
                .orElseThrow(() -> new PortfolioNotFoundException(portfolioId));
    }
}
