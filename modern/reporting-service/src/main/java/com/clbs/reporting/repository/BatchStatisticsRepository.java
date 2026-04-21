package com.clbs.reporting.repository;

import com.clbs.reporting.model.BatchStatisticsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/** Replaces the sequential read of {@code BATCH-STATS} in {@code RPTSTA00.cbl}. */
@Repository
public interface BatchStatisticsRepository
        extends JpaRepository<BatchStatisticsRecord, BatchStatisticsRecord.BatchKey> {

    List<BatchStatisticsRecord> findAllByProcessDateOrderByJobNameAscSequenceNoAsc(LocalDate processDate);

    @Query("""
            SELECT COUNT(b) AS total,
                   SUM(CASE WHEN b.returnCode = 0 THEN 1 ELSE 0 END) AS successCount,
                   SUM(CASE WHEN b.returnCode <> 0 THEN 1 ELSE 0 END) AS failedCount
            FROM BatchStatisticsRecord b
            WHERE b.processDate = :date
            """)
    BatchSummary summarize(@Param("date") LocalDate date);

    /** Projection for the batch section of {@code RPTSTA00}. */
    interface BatchSummary {
        Long getTotal();

        Long getSuccessCount();

        Long getFailedCount();
    }
}
