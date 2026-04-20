package com.portfolio.model.domain;

import com.portfolio.model.enums.Currency;
import com.portfolio.model.enums.TransactionStatus;
import com.portfolio.model.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modernized from COBOL copybook: src/copybook/common/TRNREC.cpy
 * Original: TRANSACTION-RECORD.
 */
public record Transaction(
        LocalDate transactionDate,
        LocalTime transactionTime,
        String portfolioId,
        String sequenceNumber,
        String investmentId,
        TransactionType type,
        BigDecimal quantity,
        BigDecimal price,
        BigDecimal amount,
        Currency currency,
        TransactionStatus status,
        Instant processTimestamp,
        String processUser) {
}
