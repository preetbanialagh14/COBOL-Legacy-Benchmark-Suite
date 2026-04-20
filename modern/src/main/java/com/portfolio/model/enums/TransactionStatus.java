package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from 88-level conditions in {@code src/copybook/common/TRNREC.cpy}
 * (TRN-STATUS-PEND / TRN-STATUS-DONE / TRN-STATUS-FAIL / TRN-STATUS-REV).
 */
public enum TransactionStatus implements CobolCoded {
    PENDING("P"),
    DONE("D"),
    FAILED("F"),
    REVERSED("R");

    private final String code;

    TransactionStatus(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static TransactionStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (TransactionStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown TransactionStatus code: '" + code + "'");
    }
}
