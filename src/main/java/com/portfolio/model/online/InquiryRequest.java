package com.portfolio.model.online;

import com.portfolio.model.enums.OnlineFunction;

/**
 * Modernized from COBOL copybook: src/copybook/online/INQCOM.cpy
 * Original: INQCOM-AREA (online inquiry communication area).
 */
public record InquiryRequest(
        OnlineFunction function,
        String accountNumber,
        int responseCode,
        String errorMessage) {
}
