package com.portfolio.model.error;

import java.util.Map;

/**
 * Modernized from COBOL copybook: src/copybook/common/ERRHAND.cpy
 * Original: ERR-VSAM-STATUSES / ERR-VSAM-MSGS mappings.
 *
 * @deprecated VSAM status codes are only meaningful when integrating with legacy
 *     VSAM-backed data stores. Retained for reference during the migration period;
 *     new code should use {@link com.portfolio.model.error.SqlStatusCodes} or
 *     modern exception types.
 */
@Deprecated
public final class VsamStatusCodes {

    public static final String SUCCESS = "00";
    public static final String DUPLICATE_KEY = "22";
    public static final String NOT_FOUND = "23";
    public static final String END_OF_FILE = "10";

    /** Human-readable messages for the common VSAM status codes. */
    public static final Map<String, String> MESSAGES = Map.of(
            SUCCESS, "Success",
            DUPLICATE_KEY, "Duplicate record key",
            NOT_FOUND, "Record not found",
            END_OF_FILE, "End of file");

    public static final String OTHER_MESSAGE = "Unexpected VSAM error";

    /**
     * @return the human-readable message for the given VSAM status, or
     *         {@link #OTHER_MESSAGE} if the status is not recognized.
     */
    public static String messageFor(String status) {
        return MESSAGES.getOrDefault(status, OTHER_MESSAGE);
    }

    private VsamStatusCodes() {
    }
}
