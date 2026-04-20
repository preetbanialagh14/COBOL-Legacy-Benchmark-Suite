package com.portfolio.dto.common;

import com.portfolio.model.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** DTO for {@code POSHIST-RECORD} in {@code src/copybook/db2/DBTBLS.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoshistRecord {
    private String accountNo;
    private String portfolioId;
    private LocalDate transDate;
    private LocalTime transTime;
    private TransactionType transType;
    /** PH-SECURITY-ID PIC X(12). */
    private String securityId;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal amount;
    private BigDecimal fees;
    private BigDecimal totalAmount;
    private BigDecimal costBasis;
    private BigDecimal gainLoss;
    private LocalDate processDate;
    private LocalTime processTime;
    private String programId;
    private String userId;
    private LocalDateTime auditTimestamp;
}
