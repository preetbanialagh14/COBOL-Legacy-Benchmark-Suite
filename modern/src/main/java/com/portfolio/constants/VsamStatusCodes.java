package com.portfolio.constants;

/** VSAM status codes from {@code ERR-VSAM-STATUSES} in {@code ERRHAND.cpy}. */
public final class VsamStatusCodes {
    public static final String SUCCESS = "00";
    public static final String DUPLICATE_KEY = "22";
    public static final String NOT_FOUND = "23";
    public static final String END_OF_FILE = "10";

    private VsamStatusCodes() {
    }
}
