package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code HISTREC.cpy} HIST-TYPE-PORT / HIST-TYPE-POS / HIST-TYPE-TRN. */
public enum HistoryRecordType implements CobolCoded {
    PORTFOLIO("PT"),
    POSITION("PS"),
    TRANSACTION("TR");

    private final String code;

    HistoryRecordType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static HistoryRecordType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (HistoryRecordType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown HistoryRecordType code: '" + code + "'");
    }
}
