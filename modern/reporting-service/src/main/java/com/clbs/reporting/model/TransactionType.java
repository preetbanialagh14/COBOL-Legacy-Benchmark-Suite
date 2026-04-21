package com.clbs.reporting.model;

/**
 * Mirrors the {@code TRN-TYPE} 88-level values from {@code TRNREC.cpy}:
 * BU=Buy, SL=Sell, TR=Transfer, FE=Fee.
 */
public enum TransactionType {
    BUY("BU"),
    SELL("SL"),
    TRANSFER("TR"),
    FEE("FE");

    private final String code;

    TransactionType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static TransactionType fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (TransactionType t : values()) {
            if (t.code.equals(trimmed)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown transaction type code: '" + code + "'");
    }
}
