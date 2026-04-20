package com.portfolio.model.validation;

/**
 * Modernized from COBOL copybook: src/copybook/common/PORTVAL.cpy
 * Original: VAL-RETURN-CODES + VAL-ERROR-MESSAGES (validation outcome tuple).
 */
public record ValidationResult(boolean valid, int errorCode, String errorMessage) {

    private static final ValidationResult OK = new ValidationResult(true, 0, null);

    /** @return the singleton successful validation result. */
    public static ValidationResult success() {
        return OK;
    }

    /** @return a failed validation result with the given legacy error code and message. */
    public static ValidationResult failure(int errorCode, String errorMessage) {
        return new ValidationResult(false, errorCode, errorMessage);
    }
}
