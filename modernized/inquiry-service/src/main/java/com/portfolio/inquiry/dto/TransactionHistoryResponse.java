package com.portfolio.inquiry.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Paginated response for transaction history lookups. Mirrors the HISMAP
 * BMS map (src/maps/INQSET.bms lines 53-85) which renders 10 rows per page
 * (Date, Type, Units, Price, Amount). Matches INQHIST.cbl WS-HISTORY-ENTRY
 * OCCURS 10 TIMES (lines 21-26).
 */
public record TransactionHistoryResponse(
    String accountNo,
    List<TransactionLine> history,
    int page,
    int size,
    long totalElements,
    int totalPages,
    int responseCode,
    String errorMessage,
    String traceId
) {

    public record TransactionLine(
        LocalDate transDate,
        String transType,
        BigDecimal transUnits,
        BigDecimal transPrice,
        BigDecimal transAmount
    ) {
    }
}
