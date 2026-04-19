package com.portfolio.reporting.controller;

/**
 * Wire format for {@code ?format=...} query parameter.
 *
 * <ul>
 *   <li>{@link #JSON}  -- default, {@code application/json}.</li>
 *   <li>{@link #LEGACY} -- 132-char fixed-width mirror of the COBOL output,
 *       used for byte-for-byte validation.</li>
 *   <li>{@link #CSV}   -- analytics-friendly tabular dump.</li>
 * </ul>
 */
public enum ReportFormat {
    JSON,
    LEGACY,
    CSV;

    public static ReportFormat from(String raw) {
        if (raw == null || raw.isBlank()) {
            return JSON;
        }
        try {
            return ReportFormat.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Unknown format '" + raw + "'. Use json, legacy, or csv.");
        }
    }
}
