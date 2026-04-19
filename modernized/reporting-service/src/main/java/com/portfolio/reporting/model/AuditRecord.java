package com.portfolio.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Translated from COBOL copybook AUDITLOG.cpy. */
@Entity
@Table(name = "AUDIT_LOG")
public class AuditRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AUDIT_ID")
    private Long id;

    @Column(name = "AUD_TIMESTAMP", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "SYSTEM_ID", length = 8)
    private String systemId;

    @Column(name = "USER_ID", length = 8)
    private String userId;

    @Column(name = "PROGRAM", length = 8)
    private String program;

    @Column(name = "TERMINAL", length = 8)
    private String terminal;

    @Column(name = "AUD_TYPE", length = 4)
    @Enumerated(EnumType.STRING)
    private AuditType type;

    @Column(name = "AUD_ACTION", length = 8)
    @Enumerated(EnumType.STRING)
    private AuditAction action;

    @Column(name = "AUD_STATUS", length = 4)
    @Enumerated(EnumType.STRING)
    private AuditStatus status;

    @Column(name = "PORTFOLIO_ID", length = 8)
    private String portfolioId;

    @Column(name = "ACCOUNT_NO", length = 10)
    private String accountNo;

    @Column(name = "BEFORE_IMAGE", length = 100)
    private String beforeImage;

    @Column(name = "AFTER_IMAGE", length = 100)
    private String afterImage;

    @Column(name = "MESSAGE", length = 100)
    private String message;

    public AuditRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public String getSystemId() { return systemId; }
    public void setSystemId(String systemId) { this.systemId = systemId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public String getTerminal() { return terminal; }
    public void setTerminal(String terminal) { this.terminal = terminal; }

    public AuditType getType() { return type; }
    public void setType(AuditType type) { this.type = type; }

    public AuditAction getAction() { return action; }
    public void setAction(AuditAction action) { this.action = action; }

    public AuditStatus getStatus() { return status; }
    public void setStatus(AuditStatus status) { this.status = status; }

    public String getPortfolioId() { return portfolioId; }
    public void setPortfolioId(String portfolioId) { this.portfolioId = portfolioId; }

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }

    public String getBeforeImage() { return beforeImage; }
    public void setBeforeImage(String beforeImage) { this.beforeImage = beforeImage; }

    public String getAfterImage() { return afterImage; }
    public void setAfterImage(String afterImage) { this.afterImage = afterImage; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    /** AUD-TYPE from AUDITLOG.cpy: TRAN=Transaction, USER=User action, SYST=System event. */
    public enum AuditType {
        TRANSACTION("TRAN"),
        USER_ACTION("USER"),
        SYSTEM_EVENT("SYST");

        private final String code;

        AuditType(String code) { this.code = code; }

        public String getCode() { return code; }

        public static AuditType fromCode(String code) {
            if (code == null) return null;
            for (AuditType t : values()) {
                if (t.code.equalsIgnoreCase(code.trim())) return t;
            }
            throw new IllegalArgumentException("Unknown audit type: " + code);
        }
    }

    /** AUD-ACTION from AUDITLOG.cpy. */
    public enum AuditAction {
        CREATE, UPDATE, DELETE, INQUIRE, LOGIN, LOGOUT, STARTUP, SHUTDOWN
    }

    /** AUD-STATUS from AUDITLOG.cpy: SUCC=Success, FAIL=Failure, WARN=Warning. */
    public enum AuditStatus {
        SUCCESS("SUCC"),
        FAILURE("FAIL"),
        WARNING("WARN");

        private final String code;

        AuditStatus(String code) { this.code = code; }

        public String getCode() { return code; }

        public static AuditStatus fromCode(String code) {
            if (code == null) return null;
            for (AuditStatus s : values()) {
                if (s.code.equalsIgnoreCase(code.trim())) return s;
            }
            throw new IllegalArgumentException("Unknown audit status: " + code);
        }
    }
}
