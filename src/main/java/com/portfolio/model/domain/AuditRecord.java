package com.portfolio.model.domain;

import com.portfolio.model.enums.AuditAction;
import com.portfolio.model.enums.AuditStatus;
import com.portfolio.model.enums.AuditType;

import java.time.Instant;

/**
 * Modernized from COBOL copybook: src/copybook/common/AUDITLOG.cpy
 * Original: AUDIT-RECORD.
 */
public record AuditRecord(
        Instant timestamp,
        String systemId,
        String userId,
        String program,
        String terminal,
        AuditType type,
        AuditAction action,
        AuditStatus status,
        String portfolioId,
        String accountNumber,
        String beforeImage,
        String afterImage,
        String message) {
}
