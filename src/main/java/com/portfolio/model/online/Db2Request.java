package com.portfolio.model.online;

import com.portfolio.model.enums.Db2RequestType;

/**
 * Modernized from COBOL copybook: src/copybook/online/DB2REQ.cpy
 * Original: DB2-REQUEST-AREA.
 */
public record Db2Request(
        Db2RequestType requestType,
        int responseCode,
        String connectionToken,
        int sqlCode,
        String errorMessage) {
}
