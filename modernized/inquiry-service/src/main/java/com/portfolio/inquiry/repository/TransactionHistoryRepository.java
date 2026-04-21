package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.TransactionHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Replaces the cursor-driven SELECT in INQHIST.cbl P200-GET-HISTORY
 * (lines 129-161):
 *   SELECT TRANS_DATE, TRANS_TYPE, TRANS_UNITS, TRANS_PRICE, TRANS_AMOUNT
 *   FROM POSHIST WHERE ACCOUNT_NO = ? ORDER BY TRANS_DATE DESC
 */
@Repository
public interface TransactionHistoryRepository
    extends JpaRepository<TransactionHistory, Long> {

    Page<TransactionHistory> findByAccountNoOrderByTransDateDesc(String accountNo, Pageable pageable);
}
