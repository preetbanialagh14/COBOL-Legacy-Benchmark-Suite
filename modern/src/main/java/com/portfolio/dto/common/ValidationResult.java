package com.portfolio.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO combining {@code VAL-RETURN-CODES}, {@code VAL-ERROR-MESSAGES},
 * {@code VAL-CONSTANTS}, and {@code VAL-WORK-AREAS} from
 * {@code src/copybook/common/PORTVAL.cpy}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {
    /** VAL-SUCCESS / VAL-INVALID-ID / VAL-INVALID-ACCT / VAL-INVALID-TYPE / VAL-INVALID-AMT. */
    private int returnCode;
    /** Corresponding VAL-ERR-* message. */
    private String errorMessage;
    /** VAL-MIN-AMOUNT PIC S9(13)V99 VALUE -9999999999999.99. */
    @Builder.Default
    private BigDecimal minAmount = new BigDecimal("-9999999999999.99");
    /** VAL-MAX-AMOUNT PIC S9(13)V99 VALUE +9999999999999.99. */
    @Builder.Default
    private BigDecimal maxAmount = new BigDecimal("9999999999999.99");
    /** VAL-ID-PREFIX PIC X(4) VALUE 'PORT'. */
    @Builder.Default
    private String idPrefix = "PORT";
}
