package com.portfolio.model.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modernized from COBOL copybook: src/copybook/db2/DBTBLS.cpy (POSHIST-RECORD).
 * Original: DB2 position history table row.
 */
public record PositionHistory(
        String accountNumber,
        String portfolioId,
        LocalDate transDate,
        LocalTime transTime,
        String transType,
        String securityId,
        BigDecimal quantity,
        BigDecimal price,
        BigDecimal amount,
        BigDecimal fees,
        BigDecimal totalAmount,
        BigDecimal costBasis,
        BigDecimal gainLoss,
        LocalDate processDate,
        LocalTime processTime,
        String programId,
        String userId,
        Instant auditTimestamp) {
}
