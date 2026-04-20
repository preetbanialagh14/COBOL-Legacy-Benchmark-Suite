package com.portfolio.inquiry.model.dto;

import com.portfolio.inquiry.model.entity.PortfolioMaster;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Portfolio master summary used by the {@code GET /api/v1/portfolios/{id}} endpoint.
 */
public record PortfolioResponse(
        String portfolioId,
        String accountType,
        String branchId,
        String clientId,
        String portfolioName,
        String currencyCode,
        String riskLevel,
        String status,
        LocalDate openDate,
        LocalDate closeDate,
        LocalDateTime lastMaintDate,
        String lastMaintUser
) {

    public static PortfolioResponse from(PortfolioMaster entity) {
        return new PortfolioResponse(
                trim(entity.getPortfolioId()),
                trim(entity.getAccountType()),
                trim(entity.getBranchId()),
                trim(entity.getClientId()),
                trim(entity.getPortfolioName()),
                trim(entity.getCurrencyCode()),
                trim(entity.getRiskLevel()),
                trim(entity.getStatus()),
                entity.getOpenDate(),
                entity.getCloseDate(),
                entity.getLastMaintDate(),
                trim(entity.getLastMaintUser())
        );
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
