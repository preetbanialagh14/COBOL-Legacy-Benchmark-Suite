package com.clbs.reporting.model;

/**
 * Mirrors the {@code TRN-STATUS} 88-level values from {@code TRNREC.cpy}:
 * P=Pending, D=Done, F=Failed, R=Reversed.
 */
public enum TransactionStatus {
    PENDING("P"),
    DONE("D"),
    FAILED("F"),
    REVERSED("R");

    private final String code;

    TransactionStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static TransactionStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (TransactionStatus s : values()) {
            if (s.code.equals(trimmed)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown transaction status code: '" + code + "'");
    }
}
