package com.portfolio.inquiry.service;

import com.portfolio.inquiry.config.ResilienceConfig;
import com.portfolio.inquiry.dto.TransactionHistoryResponse;
import com.portfolio.inquiry.dto.TransactionHistoryResponse.TransactionLine;
import com.portfolio.inquiry.model.TransactionHistory;
import com.portfolio.inquiry.repository.TransactionHistoryRepository;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Replaces src/programs/online/INQHIST.cbl.
 *
 * - P150-DB2-CONNECT (lines 95-127): connection pool managed by Spring /
 *   HikariCP (see {@link com.portfolio.inquiry.config.ResilienceConfig}).
 * - P200-GET-HISTORY (lines 129-161): the original SELECT
 *   <pre>SELECT TRANS_DATE, TRANS_TYPE, TRANS_UNITS, TRANS_PRICE, TRANS_AMOUNT
 *         FROM POSHIST WHERE ACCOUNT_NO = ? ORDER BY TRANS_DATE DESC</pre>
 *   is now a Spring Data JPA query returning a {@link Page}. The COBOL
 *   program fetches 10 rows at a time (WS-HISTORY-ENTRY OCCURS 10 TIMES,
 *   line 21); the default page size here is 10 to preserve that contract.
 * - DB2RECV.cbl retry semantics (max 3, 2-second interval) are applied via
 *   the Resilience4j {@code @Retry} annotation.
 */
@Service
public class TransactionHistoryService {

    public static final int DEFAULT_PAGE_SIZE = 10;
    private static final Logger log = LoggerFactory.getLogger(TransactionHistoryService.class);
    private static final String PROGRAM_ID = "INQHIST";

    private final TransactionHistoryRepository historyRepository;

    public TransactionHistoryService(TransactionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @Transactional(readOnly = true)
    @Retry(name = ResilienceConfig.DB2_RECV_RETRY)
    public TransactionHistoryResponse getHistory(String accountNo, int page, int size) {
        int effectiveSize = size > 0 ? size : DEFAULT_PAGE_SIZE;
        int effectivePage = Math.max(page, 0);
        String traceId = UUID.randomUUID().toString();
        log.info("[{}] {} P200-GET-HISTORY account={} page={} size={}",
            traceId, PROGRAM_ID, accountNo, effectivePage, effectiveSize);

        Pageable pageable = PageRequest.of(effectivePage, effectiveSize);
        Page<TransactionHistory> rows =
            historyRepository.findByAccountNoOrderByTransDateDesc(accountNo, pageable);

        List<TransactionLine> lines = rows.getContent().stream()
            .map(t -> new TransactionLine(
                t.getTransDate(),
                t.getTransType(),
                t.getTransUnits(),
                t.getTransPrice(),
                t.getTransAmount()))
            .toList();

        return new TransactionHistoryResponse(
            accountNo,
            lines,
            rows.getNumber(),
            rows.getSize(),
            rows.getTotalElements(),
            rows.getTotalPages(),
            0,
            null,
            traceId);
    }
}
