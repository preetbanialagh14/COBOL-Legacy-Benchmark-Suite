package com.portfolio.dto.common;

import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.enums.PositionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** DTO for {@code POSITION-RECORD} in {@code src/copybook/common/POSREC.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PositionRecord {
    private String portfolioId;
    private LocalDate positionDate;
    private String investmentId;
    /** POS-QUANTITY PIC S9(11)V9(4) COMP-3. */
    private BigDecimal quantity;
    /** POS-COST-BASIS PIC S9(13)V9(2) COMP-3. */
    private BigDecimal costBasis;
    /** POS-MARKET-VALUE PIC S9(13)V9(2) COMP-3. */
    private BigDecimal marketValue;
    private CurrencyCode currency;
    private PositionStatus status;
    private LocalDateTime lastMaintTimestamp;
    private String lastMaintUser;
}
