package com.portfolio.inquiry.model.dto;

import com.portfolio.inquiry.model.entity.TransactionHistory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Replaces the display data that was formatted into the BMS {@code HISMAP}
 * rows (see {@code INQSET.bms} lines 53-85). The original map exposed five
 * columns – Date, Type, Units, Price, Amount – this DTO carries a superset
 * including the portfolio, investment and currency fields also needed by
 * modern clients.
 */
public record TransactionResponse(
        String transactionId,
        String portfolioId,
        LocalDate transactionDate,
        LocalTime transactionTime,
        String investmentId,
        String transactionType,
        BigDecimal quantity,
        BigDecimal price,
        BigDecimal amount,
        String currencyCode,
        String status
) {

    public static TransactionResponse from(TransactionHistory entity) {
        return new TransactionResponse(
                trim(entity.getTransactionId()),
                trim(entity.getPortfolioId()),
                entity.getTransactionDate(),
                entity.getTransactionTime(),
                trim(entity.getInvestmentId()),
                trim(entity.getTransactionType()),
                entity.getQuantity(),
                entity.getPrice(),
                entity.getAmount(),
                trim(entity.getCurrencyCode()),
                trim(entity.getStatus())
        );
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
