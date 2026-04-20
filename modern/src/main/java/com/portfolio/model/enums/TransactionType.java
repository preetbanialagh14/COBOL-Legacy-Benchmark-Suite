package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from 88-level conditions in {@code src/copybook/common/TRNREC.cpy}
 * (TRN-TYPE-BUY / TRN-TYPE-SELL / TRN-TYPE-TRANS / TRN-TYPE-FEE).
 */
public enum TransactionType implements CobolCoded {
    BUY("BU"),
    SELL("SL"),
    TRANSFER("TR"),
    FEE("FE");

    private final String code;

    TransactionType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static TransactionType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (TransactionType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown TransactionType code: '" + code + "'");
    }
}
