package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.entity.TransactionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Replaces the DB2 cursor opened by {@code INQHIST.cbl}
 * ({@code P200-GET-HISTORY}, lines 130-134):
 * <pre>
 *     SELECT TRANS_DATE, TRANS_TYPE, TRANS_UNITS, TRANS_PRICE, TRANS_AMOUNT
 *     FROM POSHIST
 *     WHERE ACCOUNT_NO = ?
 *     ORDER BY TRANS_DATE DESC
 * </pre>
 * The original cursor fetched exactly 10 rows ({@code WS-HISTORY-ENTRY OCCURS 10 TIMES},
 * line 21); the new service uses configurable pagination with a default size of 10.
 */
@Repository
public interface TransactionRepository extends JpaRepository<TransactionHistory, String> {

    Page<TransactionHistory> findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(
            String portfolioId, Pageable pageable);
}
