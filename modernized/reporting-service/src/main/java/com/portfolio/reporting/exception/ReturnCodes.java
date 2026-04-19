package com.portfolio.reporting.exception;

/** COBOL return-code constants mirroring ERRHAND.cpy ERR-RETURN-CODES. */
public final class ReturnCodes {
    private ReturnCodes() {}

    public static final int SUCCESS = 0;
    public static final int WARNING = 4;
    public static final int ERROR = 8;
    public static final int SEVERE = 12;
    public static final int TERMINAL = 16;

    /** Map COBOL return code to HTTP status code. */
    public static int toHttpStatus(int rc) {
        if (rc == SUCCESS) return 200;
        if (rc == WARNING) return 200;
        if (rc == ERROR) return 500;
        if (rc == SEVERE) return 500;
        return 500;
    }
}
