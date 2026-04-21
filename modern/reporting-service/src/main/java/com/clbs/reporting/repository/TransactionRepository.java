package com.clbs.reporting.repository;

import com.clbs.reporting.model.TransactionRecord;
import com.clbs.reporting.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Replaces the sequential read of {@code TRANSACTION-HISTORY} in the
 * {@code 2200-PROCESS-TRANSACTIONS} paragraph of {@code RPTPOS00.cbl}.
 */
@Repository
public interface TransactionRepository
        extends JpaRepository<TransactionRecord, TransactionRecord.TransactionKey> {

    List<TransactionRecord> findAllByDateBetweenOrderByDateAscTimeAsc(
            LocalDate from, LocalDate to);

    List<TransactionRecord> findAllByDateAndTypeOrderByPortfolioIdAscTimeAsc(
            LocalDate date, TransactionType type);

    List<TransactionRecord> findAllByPortfolioIdAndDateBetweenOrderByDateAscTimeAsc(
            String portfolioId, LocalDate from, LocalDate to);

    @Query("""
            SELECT t.type AS type, COUNT(t) AS count, SUM(t.amount) AS amount
            FROM TransactionRecord t
            WHERE t.date BETWEEN :from AND :to
            GROUP BY t.type
            ORDER BY t.type ASC
            """)
    List<TransactionActivitySummary> summarizeActivity(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    /** Projection for activity summary used by {@code RPTPOS00}. */
    interface TransactionActivitySummary {
        TransactionType getType();

        long getCount();

        java.math.BigDecimal getAmount();
    }
}
