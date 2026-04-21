package com.portfolio.inquiry.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for portfolio position lookups.
 *
 * Fields correspond to the POSMAP BMS map (src/maps/INQSET.bms lines 22-49):
 * Account, Fund ID, Fund Name, Units, Cost Basis, Market Value.
 * The envelope (responseCode, errorMessage) mirrors INQCOM.cpy.
 */
public record PortfolioPositionResponse(
    String accountNo,
    List<PositionLine> positions,
    int responseCode,
    String errorMessage,
    String traceId
) {

    public static PortfolioPositionResponse ok(String accountNo, List<PositionLine> positions, String traceId) {
        return new PortfolioPositionResponse(accountNo, positions, 0, null, traceId);
    }

    public record PositionLine(
        String fundId,
        String fundName,
        BigDecimal units,
        BigDecimal costBasis,
        BigDecimal marketValue,
        String currencyCode,
        String status,
        LocalDate positionDate
    ) {
    }
}
