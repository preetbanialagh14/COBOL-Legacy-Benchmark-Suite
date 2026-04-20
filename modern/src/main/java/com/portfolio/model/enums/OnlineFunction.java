package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code INQCOM.cpy} INQCOM-MENU / PORTFOLIO / HISTORY / EXIT. */
public enum OnlineFunction implements CobolCoded {
    MENU("MENU"),
    PORTFOLIO("INQP"),
    HISTORY("INQH"),
    EXIT("EXIT");

    private final String code;

    OnlineFunction(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static OnlineFunction fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (OnlineFunction value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown OnlineFunction code: '" + code + "'");
    }
}
