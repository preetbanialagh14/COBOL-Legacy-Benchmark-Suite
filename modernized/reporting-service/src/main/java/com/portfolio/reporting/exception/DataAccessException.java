package com.portfolio.reporting.exception;

/** Thrown on unexpected data access failures.  Maps to COBOL RC=8 (ERR-ERROR). */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message) { super(message); }
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
