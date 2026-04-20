package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code BCHCON.cpy} BCT-DEP-REQUIRED / OPTIONAL / EXCLUSIVE. */
public enum DependencyType implements CobolCoded {
    REQUIRED("R"),
    OPTIONAL("O"),
    EXCLUSIVE("X");

    private final String code;

    DependencyType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static DependencyType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (DependencyType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown DependencyType code: '" + code + "'");
    }
}
