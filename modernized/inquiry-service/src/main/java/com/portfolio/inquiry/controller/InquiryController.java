package com.portfolio.inquiry.controller;

import com.portfolio.inquiry.dto.PortfolioPositionResponse;
import com.portfolio.inquiry.dto.TransactionHistoryResponse;
import com.portfolio.inquiry.security.SecurityService;
import com.portfolio.inquiry.service.PortfolioPositionService;
import com.portfolio.inquiry.service.TransactionHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Replaces the EVALUATE dispatch in src/programs/online/INQONLN.cbl
 * (lines 62-77). Each HTTP endpoint corresponds to one COBOL function code:
 *
 * <ul>
 *   <li><code>GET /api/v1/inquiry/portfolio/{accountNo}</code> &mdash;
 *       INQCOM-PORTFOLIO ("INQP").</li>
 *   <li><code>GET /api/v1/inquiry/history/{accountNo}</code> &mdash;
 *       INQCOM-HISTORY ("INQH").</li>
 *   <li><code>GET /api/v1/inquiry/health</code> &mdash; health probe.</li>
 * </ul>
 *
 * Each request runs the SECMGR three-step flow before dispatching:
 * validate user &rarr; check authorization &rarr; asynchronously log the
 * access.
 */
@RestController
@RequestMapping("/api/v1/inquiry")
@Tag(name = "Inquiry", description = "Portfolio Online Inquiry API (COBOL INQONLN modernization)")
public class InquiryController {

    private static final String RESOURCE_PORTFOLIO = "INQPORT";
    private static final String RESOURCE_HISTORY = "INQHIST";
    private static final String ACCESS_READ = "READ";

    private final PortfolioPositionService portfolioService;
    private final TransactionHistoryService historyService;
    private final SecurityService securityService;

    public InquiryController(PortfolioPositionService portfolioService,
                             TransactionHistoryService historyService,
                             SecurityService securityService) {
        this.portfolioService = portfolioService;
        this.historyService = historyService;
        this.securityService = securityService;
    }

    @Operation(summary = "Retrieve portfolio positions for an account (COBOL INQP function)")
    @GetMapping("/portfolio/{accountNo}")
    public ResponseEntity<PortfolioPositionResponse> getPortfolio(@PathVariable String accountNo) {
        String user = runSecmgrFlow(RESOURCE_PORTFOLIO);
        PortfolioPositionResponse body = portfolioService.getPosition(accountNo);
        securityService.logAccess(user, null, "INQP", RESOURCE_PORTFOLIO, ACCESS_READ, "S");
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Retrieve paginated transaction history (COBOL INQH function)")
    @GetMapping("/history/{accountNo}")
    public ResponseEntity<TransactionHistoryResponse> getHistory(
        @PathVariable String accountNo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {
        String user = runSecmgrFlow(RESOURCE_HISTORY);
        TransactionHistoryResponse body = historyService.getHistory(accountNo, page, size);
        securityService.logAccess(user, null, "INQH", RESOURCE_HISTORY, ACCESS_READ, "S");
        return ResponseEntity.ok(body);
    }

    @Operation(summary = "Service health check")
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "inquiry-service",
            "modernizes", "INQONLN,INQPORT,INQHIST,SECMGR,DB2ONLN,DB2RECV,CURSMGR,ERRHNDL"
        ));
    }

    /**
     * Mirrors SECMGR.cbl's validate -> authorize pipeline. Returns the
     * authenticated user id for subsequent audit logging.
     */
    private String runSecmgrFlow(String resource) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String rawName = auth != null ? auth.getName() : null;
        String user = (rawName == null || rawName.isBlank()
            || "anonymousUser".equalsIgnoreCase(rawName))
            ? "ANONYMOUS" : rawName;
        securityService.validateUser(user, null);
        securityService.checkAuth(user, resource, ACCESS_READ);
        return user;
    }
}
