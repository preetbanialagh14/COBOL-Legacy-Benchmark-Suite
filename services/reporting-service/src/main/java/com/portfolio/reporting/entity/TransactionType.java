package com.portfolio.reporting.entity;

/**
 * TRN-TYPE values from TRNREC.cpy: BU=BUY, SL=SELL, TR=TRANSFER, FE=FEE.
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
