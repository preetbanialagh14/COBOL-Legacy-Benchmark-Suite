package com.portfolio.dto.common;

import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.enums.TransactionStatus;
import com.portfolio.model.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** DTO for {@code TRANSACTION-RECORD} in {@code src/copybook/common/TRNREC.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRecord {
    /** TRN-DATE PIC X(08) YYYYMMDD. */
    private LocalDate transactionDate;
    /** TRN-TIME PIC X(06) HHMMSS. */
    private LocalTime transactionTime;
    /** TRN-PORTFOLIO-ID PIC X(08). */
    private String portfolioId;
    /** TRN-SEQUENCE-NO PIC X(06). */
    private String sequenceNo;
    /** TRN-INVESTMENT-ID PIC X(10). */
    private String investmentId;
    /** TRN-TYPE PIC X(02). */
    private TransactionType type;
    /** TRN-QUANTITY PIC S9(11)V9(4) COMP-3. */
    private BigDecimal quantity;
    /** TRN-PRICE PIC S9(11)V9(4) COMP-3. */
    private BigDecimal price;
    /** TRN-AMOUNT PIC S9(13)V9(2) COMP-3. */
    private BigDecimal amount;
    /** TRN-CURRENCY PIC X(03). */
    private CurrencyCode currency;
    /** TRN-STATUS PIC X(01). */
    private TransactionStatus status;
    /** TRN-PROCESS-DATE PIC X(26) timestamp. */
    private LocalDateTime processTimestamp;
    /** TRN-PROCESS-USER PIC X(08). */
    private String processUser;
}
