package com.portfolio.model.error;

/**
 * Modernized from COBOL copybook: src/copybook/db2/SQLCA.cpy
 * Original: SQL-STATUS-CODES (DB2 SQLSTATE literals).
 */
public final class SqlStatusCodes {

    public static final String SUCCESS = "00000";
    public static final String NOT_FOUND = "02000";
    public static final String DUPLICATE_KEY = "23505";
    public static final String DEADLOCK = "40001";
    public static final String TIMEOUT = "40003";
    public static final String CONNECTION_ERROR = "08001";
    public static final String DB_ERROR = "58004";

    private SqlStatusCodes() {
    }
}
