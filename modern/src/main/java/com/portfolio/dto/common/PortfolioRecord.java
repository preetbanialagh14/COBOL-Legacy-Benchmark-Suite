package com.portfolio.dto.common;

import com.portfolio.model.enums.ClientType;
import com.portfolio.model.enums.PortfolioStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for {@code PORT-RECORD} in {@code src/copybook/common/PORTFLIO.cpy}.
 * COMP-3 fields are represented as {@link BigDecimal}; FILLER fields are dropped.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioRecord {
    /** PORT-ID PIC X(8). */
    private String portfolioId;
    /** PORT-ACCOUNT-NO PIC X(10). */
    private String accountNo;
    /** PORT-CLIENT-NAME PIC X(30). */
    private String clientName;
    /** PORT-CLIENT-TYPE PIC X(1) (88-levels: I/C/T). */
    private ClientType clientType;
    /** PORT-CREATE-DATE PIC 9(8) (YYYYMMDD). */
    private LocalDate createDate;
    /** PORT-LAST-MAINT PIC 9(8) (YYYYMMDD). */
    private LocalDate lastMaintDate;
    /** PORT-STATUS PIC X(1) (88-levels: A/C/S). */
    private PortfolioStatus status;
    /** PORT-TOTAL-VALUE PIC S9(13)V99 COMP-3. */
    private BigDecimal totalValue;
    /** PORT-CASH-BALANCE PIC S9(13)V99 COMP-3. */
    private BigDecimal cashBalance;
    /** PORT-LAST-USER PIC X(8). */
    private String lastUser;
    /** PORT-LAST-TRANS PIC 9(8) (YYYYMMDD). */
    private LocalDate lastTransDate;
}
