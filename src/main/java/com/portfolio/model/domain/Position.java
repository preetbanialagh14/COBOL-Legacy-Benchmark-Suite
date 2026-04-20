package com.portfolio.model.domain;

import com.portfolio.model.enums.Currency;
import com.portfolio.model.enums.PositionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Modernized from COBOL copybook: src/copybook/common/POSREC.cpy
 * Original: POSITION-RECORD.
 */
public record Position(
        String portfolioId,
        LocalDate positionDate,
        String investmentId,
        BigDecimal quantity,
        BigDecimal costBasis,
        BigDecimal marketValue,
        Currency currency,
        PositionStatus status,
        Instant lastMaintenanceTimestamp,
        String lastMaintenanceUser) {
}
