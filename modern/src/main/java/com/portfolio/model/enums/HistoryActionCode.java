package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code HISTREC.cpy} HIST-ACTION-ADD / HIST-ACTION-CHG / HIST-ACTION-DEL. */
public enum HistoryActionCode implements CobolCoded {
    ADD("A"),
    CHANGE("C"),
    DELETE("D");

    private final String code;

    HistoryActionCode(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static HistoryActionCode fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (HistoryActionCode value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown HistoryActionCode code: '" + code + "'");
    }
}
