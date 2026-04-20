package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code PRCSEQ.cpy} PSR-TYPE-INIT / PROC / RPT / TERM. */
public enum ProcessSequenceType implements CobolCoded {
    INIT("INI"),
    PROCESS("PRC"),
    REPORT("RPT"),
    TERMINATE("TRM");

    private final String code;

    ProcessSequenceType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ProcessSequenceType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ProcessSequenceType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ProcessSequenceType code: '" + code + "'");
    }
}
