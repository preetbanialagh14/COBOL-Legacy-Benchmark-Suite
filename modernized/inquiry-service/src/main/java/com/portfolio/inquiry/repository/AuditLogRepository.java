package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.AuditLogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Backs SECMGR.cbl P300-LOG-ACCESS (lines 105-133) INSERT INTO AUDITLOG.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntry, Long> {
}
