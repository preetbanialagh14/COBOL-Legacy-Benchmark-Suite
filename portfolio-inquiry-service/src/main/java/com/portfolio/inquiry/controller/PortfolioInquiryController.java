package com.portfolio.inquiry.controller;

import com.portfolio.inquiry.model.dto.PortfolioResponse;
import com.portfolio.inquiry.model.dto.PositionResponse;
import com.portfolio.inquiry.model.dto.TransactionResponse;
import com.portfolio.inquiry.service.PortfolioService;
import com.portfolio.inquiry.service.PositionService;
import com.portfolio.inquiry.service.TransactionHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST facade that replaces {@code INQONLN.cbl}'s EVALUATE routing logic
 * (lines 62-77): {@code 'INQP'} → {@link #getPositions(String)} (formerly
 * {@code INQPORT}), {@code 'INQH'} → {@link #getTransactions(String, int, int)}
 * (formerly {@code INQHIST}).
 *
 * <p>Security translates the 3-step {@code SECMGR} call in
 * {@code P050-SECURITY-CHECK} (lines 139-170) into Spring Security:
 * request-level auth (JWT/basic), method-level
 * {@code @PreAuthorize("hasRole('PORTFOLIO_READ')")} for resource
 * authorization, and request logging for the audit step.</p>
 */
@RestController
@RequestMapping("/api/v1/portfolios")
@Validated
@Tag(name = "Portfolio Inquiry",
        description = "Replaces COBOL programs INQONLN, INQPORT and INQHIST.")
public class PortfolioInquiryController {

    private final PositionService positionService;
    private final TransactionHistoryService transactionHistoryService;
    private final PortfolioService portfolioService;

    public PortfolioInquiryController(PositionService positionService,
                                      TransactionHistoryService transactionHistoryService,
                                      PortfolioService portfolioService) {
        this.positionService = positionService;
        this.transactionHistoryService = transactionHistoryService;
        this.portfolioService = portfolioService;
    }

    @Operation(
            summary = "Get portfolio master",
            description = "Returns portfolio master metadata (replaces PORTMSTR read)."
    )
    @GetMapping("/{portfolioId}")
    @PreAuthorize("hasRole('PORTFOLIO_READ')")
    public ResponseEntity<PortfolioResponse> getPortfolio(
            @PathVariable @NotBlank String portfolioId) {
        return ResponseEntity.ok(portfolioService.getPortfolio(portfolioId));
    }

    @Operation(
            summary = "Get current positions (replaces INQPORT.cbl)",
            description = "Returns the list of current positions for the given portfolio. "
                    + "Equivalent to the VSAM keyed read in INQPORT P200-GET-POSITION."
    )
    @GetMapping("/{portfolioId}/positions")
    @PreAuthorize("hasRole('PORTFOLIO_READ')")
    public ResponseEntity<List<PositionResponse>> getPositions(
            @PathVariable @NotBlank String portfolioId) {
        return ResponseEntity.ok(positionService.getPositions(portfolioId));
    }

    @Operation(
            summary = "Get transaction history (replaces INQHIST.cbl)",
            description = "Returns a page of transactions ordered by (date DESC, time DESC). "
                    + "The default page size of 10 mirrors WS-HISTORY-ENTRY OCCURS 10 TIMES."
    )
    @GetMapping("/{portfolioId}/transactions")
    @PreAuthorize("hasRole('PORTFOLIO_READ')")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @PathVariable @NotBlank String portfolioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(transactionHistoryService.getTransactionHistory(portfolioId, page, size));
    }
}
