package com.portfolio.dto.online;

import com.portfolio.model.enums.OnlineFunction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO for {@code INQCOM-AREA} in {@code src/copybook/online/INQCOM.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InquiryRequest {
    private OnlineFunction function;
    /** INQCOM-ACCOUNT-NO PIC X(10). */
    private String accountNo;
    /** INQCOM-RESPONSE-CODE PIC S9(8) COMP. */
    private int responseCode;
    /** INQCOM-ERROR-MSG PIC X(80). */
    private String errorMessage;
}
