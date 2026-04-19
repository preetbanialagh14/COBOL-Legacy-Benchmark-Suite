package com.portfolio.reporting.repository;

import com.portfolio.reporting.entity.AuditEntry;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

    List<AuditEntry> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

    List<AuditEntry> findByProgram(String program);
}
