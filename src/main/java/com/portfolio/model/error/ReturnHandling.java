package com.portfolio.model.error;

import com.portfolio.model.enums.ActionFlag;
import com.portfolio.model.enums.ErrorType;

/**
 * Modernized from COBOL copybook: src/copybook/common/RETHND.cpy
 * Original: RETURN-HANDLING structure.
 */
public record ReturnHandling(
        int returnCode,
        int reasonCode,
        String moduleId,
        String functionId,
        String programName,
        String paragraphName,
        String errorRoutine,
        ErrorType errorType,
        String errorCode,
        String errorText,
        String systemCode,
        String systemMessage,
        ActionFlag actionFlag,
        int retryCount,
        int maxRetries) {

    public static final int DEFAULT_MAX_RETRIES = 3;
}
