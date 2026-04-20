package com.portfolio.model.domain;

import com.portfolio.model.enums.ClientType;
import com.portfolio.model.enums.PortfolioStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modernized from COBOL copybook: src/copybook/common/PORTFLIO.cpy
 * Original: PORT-RECORD (VSAM KSDS master record).
 *
 * <p>Composite key: {@link #portfolioId()} + {@link #accountNumber()}.
 * Monetary fields preserve the exact decimal precision of the COBOL
 * COMP-3 fields ({@code S9(13)V99} -> scale 2).
 */
public record Portfolio(
        String portfolioId,
        String accountNumber,
        String clientName,
        ClientType clientType,
        LocalDate createDate,
        LocalDate lastMaintenanceDate,
        PortfolioStatus status,
        BigDecimal totalValue,
        BigDecimal cashBalance,
        String lastUser,
        LocalDate lastTransactionDate) {
}
