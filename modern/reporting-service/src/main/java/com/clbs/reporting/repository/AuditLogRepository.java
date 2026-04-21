package com.clbs.reporting.repository;

import com.clbs.reporting.model.AuditRecord;
import com.clbs.reporting.model.AuditStatus;
import com.clbs.reporting.model.AuditType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Replaces the sequential read of {@code AUDIT-FILE} in the
 * {@code 2100-PROCESS-AUDIT-TRAIL} paragraph of {@code RPTAUD00.cbl}.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditRecord, Long> {

    List<AuditRecord> findAllByTimestampBetweenOrderByTimestampAsc(Instant from, Instant to);

    List<AuditRecord> findAllByTypeAndTimestampBetweenOrderByTimestampAsc(
            AuditType type, Instant from, Instant to);

    List<AuditRecord> findAllByStatusAndTimestampBetweenOrderByTimestampAsc(
            AuditStatus status, Instant from, Instant to);

    @Query("""
            SELECT a.type AS type, a.action AS action, COUNT(a) AS count
            FROM AuditRecord a
            WHERE a.timestamp BETWEEN :from AND :to
            GROUP BY a.type, a.action
            ORDER BY a.type ASC, a.action ASC
            """)
    List<AuditSummary> summarize(@Param("from") Instant from, @Param("to") Instant to);

    /** Projection used by {@code RPTAUD00} audit summary section. */
    interface AuditSummary {
        AuditType getType();

        com.clbs.reporting.model.AuditAction getAction();

        long getCount();
    }
}
