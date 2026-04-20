package com.portfolio.model.validation;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Modernized from COBOL copybook: src/copybook/common/PORTVAL.cpy
 * Original: VAL-CONSTANTS + VAL-ERROR-MESSAGES (portfolio validation rules).
 */
public final class PortfolioValidator {

    /** VAL-MIN-AMOUNT: lower bound of a valid monetary amount. */
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("-9999999999999.99");

    /** VAL-MAX-AMOUNT: upper bound of a valid monetary amount. */
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999999.99");

    /** VAL-ID-PREFIX: required prefix of a portfolio identifier. */
    public static final String ID_PREFIX = "PORT";

    // VAL-RETURN-CODES
    public static final int CODE_SUCCESS = 0;
    public static final int CODE_INVALID_ID = 1;
    public static final int CODE_INVALID_ACCT = 2;
    public static final int CODE_INVALID_TYPE = 3;
    public static final int CODE_INVALID_AMT = 4;

    // VAL-ERROR-MESSAGES
    static final String MSG_INVALID_ID = "Invalid Portfolio ID format";
    static final String MSG_INVALID_ACCT = "Invalid Account Number format";
    static final String MSG_INVALID_TYPE = "Invalid Investment Type";
    static final String MSG_INVALID_AMT = "Amount outside valid range";

    /** Supported investment type codes mirrored from {@link com.portfolio.model.enums.TransactionType}. */
    private static final Set<String> VALID_INVESTMENT_TYPES = Set.of("BU", "SL", "TR", "FE");

    private PortfolioValidator() {
    }

    /**
     * Validates a portfolio identifier. Portfolio IDs are 8 characters and must
     * start with {@link #ID_PREFIX}.
     */
    public static ValidationResult validatePortfolioId(String id) {
        if (id == null || id.length() != 8 || !id.startsWith(ID_PREFIX)) {
            return ValidationResult.failure(CODE_INVALID_ID, MSG_INVALID_ID);
        }
        return ValidationResult.success();
    }

    /**
     * Validates a 10-character numeric account number.
     */
    public static ValidationResult validateAccountNumber(String acctNo) {
        if (acctNo == null || acctNo.length() != 10 || !acctNo.chars().allMatch(Character::isDigit)) {
            return ValidationResult.failure(CODE_INVALID_ACCT, MSG_INVALID_ACCT);
        }
        return ValidationResult.success();
    }

    /**
     * Validates that a monetary amount falls within the legacy
     * {@code S9(13)V99} bounds.
     */
    public static ValidationResult validateAmount(BigDecimal amount) {
        if (amount == null
                || amount.compareTo(MIN_AMOUNT) < 0
                || amount.compareTo(MAX_AMOUNT) > 0) {
            return ValidationResult.failure(CODE_INVALID_AMT, MSG_INVALID_AMT);
        }
        return ValidationResult.success();
    }

    /**
     * Validates that the supplied code is one of the supported investment /
     * transaction types.
     */
    public static ValidationResult validateInvestmentType(String type) {
        if (type == null || !VALID_INVESTMENT_TYPES.contains(type)) {
            return ValidationResult.failure(CODE_INVALID_TYPE, MSG_INVALID_TYPE);
        }
        return ValidationResult.success();
    }
}
