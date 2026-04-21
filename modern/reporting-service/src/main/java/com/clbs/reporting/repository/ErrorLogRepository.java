package com.clbs.reporting.repository;

import com.clbs.reporting.model.ErrorLogRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Replaces the sequential read of {@code ERROR-FILE} in the
 * {@code 2200-PROCESS-ERROR-LOG} paragraph of {@code RPTAUD00.cbl}.
 */
@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLogRecord, Long> {

    List<ErrorLogRecord> findAllByTimestampBetweenOrderByTimestampAsc(Instant from, Instant to);

    @Query("""
            SELECT e.program AS program, e.severity AS severity, COUNT(e) AS count
            FROM ErrorLogRecord e
            WHERE e.timestamp BETWEEN :from AND :to
            GROUP BY e.program, e.severity
            ORDER BY e.program ASC, e.severity DESC
            """)
    List<ErrorSummary> summarize(@Param("from") Instant from, @Param("to") Instant to);

    /** Projection for the error summary section. */
    interface ErrorSummary {
        String getProgram();

        Integer getSeverity();

        long getCount();
    }
}
