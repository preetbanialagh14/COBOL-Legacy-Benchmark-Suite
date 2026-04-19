package com.portfolio.reporting.util;

/**
 * Translation of {@code src/copybook/common/RTNCODE.cpy} plus the error
 * return-code semantics from {@code ERRHAND.cpy}:
 *
 * <pre>
 *   0  Success   ERR-SUCCESS
 *   4  Warning   ERR-WARNING
 *   8  Error     ERR-ERROR
 *   12 Severe    ERR-SEVERE   (what the report programs raise on open-failure)
 *   16 Terminal  ERR-TERMINAL
 * </pre>
 *
 * <p>Use {@link #record(int)} to fold a new return code into the tracker;
 * the highest value seen is preserved, mirroring the RC-HIGHEST-CODE field.</p>
 */
public class ReturnCodeTracker {

    public static final int RC_SUCCESS = 0;
    public static final int RC_WARNING = 4;
    public static final int RC_ERROR = 8;
    public static final int RC_SEVERE = 12;
    public static final int RC_TERMINAL = 16;

    private int currentCode;
    private int highestCode;

    public int getCurrentCode() {
        return currentCode;
    }

    public int getHighestCode() {
        return highestCode;
    }

    public void record(int code) {
        this.currentCode = code;
        if (code > this.highestCode) {
            this.highestCode = code;
        }
    }

    public Status status() {
        return Status.fromCode(highestCode);
    }

    /** Mirrors the RC-STATUS 88-levels. */
    public enum Status {
        SUCCESS, WARNING, ERROR, SEVERE, TERMINAL;

        public static Status fromCode(int code) {
            if (code >= RC_TERMINAL) {
                return TERMINAL;
            }
            if (code >= RC_SEVERE) {
                return SEVERE;
            }
            if (code >= RC_ERROR) {
                return ERROR;
            }
            if (code >= RC_WARNING) {
                return WARNING;
            }
            return SUCCESS;
        }
    }
}
