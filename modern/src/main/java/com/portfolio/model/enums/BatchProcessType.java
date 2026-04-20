package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code BCHCON.cpy} BCT-TYPE-INITIAL / UPDATE / REPORT / CLEANUP. */
public enum BatchProcessType implements CobolCoded {
    INITIAL("INI"),
    UPDATE("UPD"),
    REPORT("RPT"),
    CLEANUP("CLN");

    private final String code;

    BatchProcessType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static BatchProcessType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (BatchProcessType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown BatchProcessType code: '" + code + "'");
    }
}
