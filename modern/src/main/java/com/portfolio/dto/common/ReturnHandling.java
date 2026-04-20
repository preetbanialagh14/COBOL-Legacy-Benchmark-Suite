package com.portfolio.dto.common;

import com.portfolio.model.enums.ErrorType;
import com.portfolio.model.enums.ReturnAction;
import com.portfolio.model.enums.ReturnCodeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for {@code RETURN-HANDLING} in {@code src/copybook/common/RETHND.cpy}.
 * Mirrors the nested COBOL structure using nested classes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnHandling {
    private ReturnStatus status;
    private ReturnDetails details;
    private ReturnActions actions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReturnStatus {
        /** RETURN-CODE PIC S9(4) COMP. */
        private int returnCode;
        /** REASON-CODE PIC S9(4) COMP. */
        private int reasonCode;
        /** MODULE-ID PIC X(8). */
        private String moduleId;
        /** FUNCTION-ID PIC X(8). */
        private String functionId;
        /** Derived from the 88-level conditions on RETURN-CODE. */
        private ReturnCodeStatus statusCode;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReturnDetails {
        private ErrorLocation errorLocation;
        private ErrorInfo errorInfo;
        /** SYSTEM-CODE PIC X(4). */
        private String systemCode;
        /** SYSTEM-MSG PIC X(80). */
        private String systemMessage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorLocation {
        private String programName;
        private String paragraphName;
        private String errorRoutine;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorInfo {
        private ErrorType errorType;
        /** ERROR-CODE PIC X(4). */
        private String errorCode;
        /** ERROR-TEXT PIC X(80). */
        private String errorText;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReturnActions {
        private ReturnAction actionFlag;
        private int retryCount;
        /** MAX-RETRIES PIC 9(2) COMP VALUE 3. */
        @Builder.Default
        private int maxRetries = 3;
    }
}
