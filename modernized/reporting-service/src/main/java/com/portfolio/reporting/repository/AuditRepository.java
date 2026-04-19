package com.portfolio.reporting.repository;

import com.portfolio.reporting.model.AuditRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditRepository extends JpaRepository<AuditRecord, Long> {

    List<AuditRecord> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    long countByStatus(AuditRecord.AuditStatus status);

    long countByType(AuditRecord.AuditType type);
}
