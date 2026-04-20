package com.portfolio.dto.online;

import com.portfolio.model.enums.Db2RequestType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO for {@code DB2-REQUEST-AREA} in {@code src/copybook/online/DB2REQ.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Db2Request {
    private Db2RequestType requestType;
    /** DB2-RESPONSE-CODE PIC S9(8) COMP. */
    private int responseCode;
    /** DB2-CONNECTION-TOKEN PIC X(16). */
    private String connectionToken;
    /** DB2-SQLCODE PIC S9(9) COMP. */
    private int sqlCode;
    /** DB2-ERROR-MSG PIC X(80). */
    private String errorMessage;
}
