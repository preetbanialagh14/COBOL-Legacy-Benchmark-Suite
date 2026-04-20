package com.portfolio.constants;

/** Standard error codes from {@code STD-ERROR-CODES} in {@code RETHND.cpy}. */
public final class StandardErrorCodes {
    public static final String INVALID_DATA = "E001";
    public static final String NOT_FOUND = "E002";
    public static final String DUPLICATE = "E003";
    public static final String FILE_ERROR = "E004";
    public static final String DB_ERROR = "E005";
    public static final String SECURITY = "E006";
    public static final String PROCESSING = "E007";
    public static final String VALIDATION = "E008";
    public static final String VERSION = "E009";
    public static final String TIMEOUT = "E010";

    private StandardErrorCodes() {
    }
}
