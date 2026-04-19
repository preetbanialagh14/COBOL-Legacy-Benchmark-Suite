package com.portfolio.reporting.exception;

import com.portfolio.reporting.util.ReturnCodeTracker;

/**
 * Thrown to signal a non-trivial report-generation failure. The return code
 * semantics mirror {@code ERRHAND.cpy}: the COBOL report programs move
 * {@link ReturnCodeTracker#RC_SEVERE 12} into RETURN-CODE on file-open
 * failure, so that is the default here.
 */
public class ReportGenerationException extends RuntimeException {

    private final int returnCode;

    public ReportGenerationException(String message) {
        this(message, ReturnCodeTracker.RC_SEVERE);
    }

    public ReportGenerationException(String message, int returnCode) {
        super(message);
        this.returnCode = returnCode;
    }

    public ReportGenerationException(String message, int returnCode, Throwable cause) {
        super(message, cause);
        this.returnCode = returnCode;
    }

    public int getReturnCode() {
        return returnCode;
    }
}
