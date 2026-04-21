package com.clbs.reporting.repository;

import com.clbs.reporting.model.PositionRecord;
import com.clbs.reporting.model.PositionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Replaces the sequential read of {@code POSITION-MASTER} in the
 * {@code 2100-READ-POSITIONS} paragraph of {@code RPTPOS00.cbl}.
 */
@Repository
public interface PositionRepository
        extends JpaRepository<PositionRecord, PositionRecord.PositionKey> {

    /**
     * Replicates the sequential read of {@code POSITION-MASTER} ordered by
     * portfolio identifier.
     */
    List<PositionRecord> findAllByStatusOrderByPortfolioIdAscInvestmentIdAsc(
            PositionStatus status);

    List<PositionRecord> findAllByDateOrderByPortfolioIdAscInvestmentIdAsc(LocalDate date);

    List<PositionRecord> findAllByPortfolioIdOrderByDateDescInvestmentIdAsc(
            String portfolioId);

    @Query("""
            SELECT p FROM PositionRecord p
            WHERE p.status = :status
              AND p.date = :date
            ORDER BY p.portfolioId ASC, p.investmentId ASC
            """)
    List<PositionRecord> findSnapshotForReport(
            @Param("date") LocalDate date,
            @Param("status") PositionStatus status);
}
