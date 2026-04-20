package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code COMMON.cpy} CURR-USD / EUR / GBP / JPY / CAD. */
public enum CurrencyCode implements CobolCoded {
    USD("USD"),
    EUR("EUR"),
    GBP("GBP"),
    JPY("JPY"),
    CAD("CAD");

    private final String code;

    CurrencyCode(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static CurrencyCode fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CurrencyCode value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown CurrencyCode code: '" + code + "'");
    }
}
