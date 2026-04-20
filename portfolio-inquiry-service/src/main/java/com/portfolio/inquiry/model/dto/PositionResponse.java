package com.portfolio.inquiry.model.dto;

import com.portfolio.inquiry.model.entity.InvestmentPosition;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Replaces the display data that was formatted onto the BMS {@code POSMAP}
 * (see {@code INQSET.bms} lines 23-49).
 */
public record PositionResponse(
        String portfolioId,
        String investmentId,
        LocalDate positionDate,
        BigDecimal quantity,
        BigDecimal costBasis,
        BigDecimal marketValue,
        String currencyCode,
        String status
) {

    public static PositionResponse from(InvestmentPosition entity) {
        return new PositionResponse(
                trim(entity.getPortfolioId()),
                trim(entity.getInvestmentId()),
                entity.getPositionDate(),
                entity.getQuantity(),
                entity.getCostBasis(),
                entity.getMarketValue(),
                trim(entity.getCurrencyCode()),
                trim(entity.getPosStatus())
        );
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
