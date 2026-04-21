package com.clbs.reporting.formatter;

/** Thrown when a {@link ReportFormatter} fails while rendering a report. */
public class UncheckedFormatException extends RuntimeException {

    public UncheckedFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
