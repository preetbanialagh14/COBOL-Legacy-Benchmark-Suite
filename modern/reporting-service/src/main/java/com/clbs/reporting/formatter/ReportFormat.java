package com.clbs.reporting.formatter;

/** Supported report output formats. */
public enum ReportFormat {
    JSON("application/json"),
    CSV("text/csv"),
    PDF("application/pdf"),
    /**
     * Legacy 132-character fixed-width text format matching the byte layout of
     * the original COBOL reports (PIC X(132) record, with report headers and
     * detail lines preserved).
     */
    LEGACY_TEXT("text/plain");

    private final String contentType;

    ReportFormat(String contentType) {
        this.contentType = contentType;
    }

    public String contentType() {
        return contentType;
    }

    public static ReportFormat fromString(String value) {
        if (value == null || value.isBlank()) {
            return JSON;
        }
        return switch (value.trim().toLowerCase()) {
            case "json" -> JSON;
            case "csv" -> CSV;
            case "pdf" -> PDF;
            case "text", "txt", "legacy" -> LEGACY_TEXT;
            default -> throw new IllegalArgumentException(
                    "Unsupported report format: " + value);
        };
    }
}
