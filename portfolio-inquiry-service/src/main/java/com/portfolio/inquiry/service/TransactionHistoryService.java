package com.portfolio.inquiry.service;

import com.portfolio.inquiry.exception.PortfolioNotFoundException;
import com.portfolio.inquiry.model.dto.TransactionResponse;
import com.portfolio.inquiry.repository.PortfolioRepository;
import com.portfolio.inquiry.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Replacement for {@code INQHIST.cbl}.
 *
 * <p>The original program opened a managed DB2 cursor
 * ({@code P150-DB2-CONNECT} → {@code CURSMGR}), fetched up to 10 rows
 * ordered by {@code TRANS_DATE DESC}, and formatted them onto {@code HISMAP}.
 * That entire lifecycle (connect / declare / open / fetch / close) is now
 * handled by Spring's managed {@code DataSource} + JPA query, and pagination
 * is exposed to callers.</p>
 */
@Service
public class TransactionHistoryService {

    /**
     * Matches {@code WS-HISTORY-ENTRY OCCURS 10 TIMES} from
     * {@code INQHIST.cbl} (line 21).
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    private final TransactionRepository transactionRepository;
    private final PortfolioRepository portfolioRepository;

    public TransactionHistoryService(TransactionRepository transactionRepository,
                                     PortfolioRepository portfolioRepository) {
        this.transactionRepository = transactionRepository;
        this.portfolioRepository = portfolioRepository;
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getTransactionHistory(String portfolioId, int page, int size) {
        if (!portfolioRepository.existsById(portfolioId)) {
            throw new PortfolioNotFoundException(portfolioId);
        }
        int effectivePage = Math.max(page, 0);
        int effectiveSize = size <= 0 ? DEFAULT_PAGE_SIZE : size;
        Pageable pageable = PageRequest.of(effectivePage, effectiveSize);
        return transactionRepository
                .findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(portfolioId, pageable)
                .map(TransactionResponse::from);
    }
}
