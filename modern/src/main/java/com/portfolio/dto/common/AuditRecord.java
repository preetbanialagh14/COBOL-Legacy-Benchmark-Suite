package com.portfolio.dto.common;

import com.portfolio.model.enums.AuditAction;
import com.portfolio.model.enums.AuditStatus;
import com.portfolio.model.enums.AuditType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** DTO for {@code AUDIT-RECORD} in {@code src/copybook/common/AUDITLOG.cpy}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditRecord {
    private LocalDateTime timestamp;
    /** AUD-SYSTEM-ID PIC X(8). */
    private String systemId;
    private String userId;
    private String program;
    private String terminal;
    private AuditType type;
    private AuditAction action;
    private AuditStatus status;
    private String portfolioId;
    private String accountNo;
    /** AUD-BEFORE-IMAGE PIC X(100). */
    private String beforeImage;
    /** AUD-AFTER-IMAGE PIC X(100). */
    private String afterImage;
    /** AUD-MESSAGE PIC X(100). */
    private String message;
}
