package com.portfolio.reporting.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Maps the AUDIT_TRAIL table (derived from AUDITLOG.cpy).
 */
@Entity
@Table(name = "AUDIT_TRAIL")
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "AUD_TIMESTAMP", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "AUD_SYSTEM_ID", length = 8, nullable = false)
    private String systemId;

    @Column(name = "AUD_USER_ID", length = 8, nullable = false)
    private String userId;

    @Column(name = "AUD_PROGRAM", length = 8, nullable = false)
    private String program;

    @Column(name = "AUD_TERMINAL", length = 8)
    private String terminal;

    @Column(name = "AUD_TYPE", length = 4, nullable = false,
            columnDefinition = "CHAR(4)")
    private AuditType type;

    @Column(name = "AUD_ACTION", length = 8, nullable = false,
            columnDefinition = "CHAR(8)")
    private AuditAction action;

    @Column(name = "AUD_STATUS", length = 4, nullable = false,
            columnDefinition = "CHAR(4)")
    private AuditStatus status;

    @Column(name = "AUD_PORTFOLIO_ID", length = 8)
    private String portfolioId;

    @Column(name = "AUD_ACCOUNT_NO", length = 10)
    private String accountNo;

    @Column(name = "AUD_BEFORE_IMAGE", length = 100)
    private String beforeImage;

    @Column(name = "AUD_AFTER_IMAGE", length = 100)
    private String afterImage;

    @Column(name = "AUD_MESSAGE", length = 100)
    private String message;

    public AuditEntry() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getSystemId() {
        return systemId;
    }

    public void setSystemId(String systemId) {
        this.systemId = systemId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public String getTerminal() {
        return terminal;
    }

    public void setTerminal(String terminal) {
        this.terminal = terminal;
    }

    public AuditType getType() {
        return type;
    }

    public void setType(AuditType type) {
        this.type = type;
    }

    public AuditAction getAction() {
        return action;
    }

    public void setAction(AuditAction action) {
        this.action = action;
    }

    public AuditStatus getStatus() {
        return status;
    }

    public void setStatus(AuditStatus status) {
        this.status = status;
    }

    public String getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(String portfolioId) {
        this.portfolioId = portfolioId;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public void setAccountNo(String accountNo) {
        this.accountNo = accountNo;
    }

    public String getBeforeImage() {
        return beforeImage;
    }

    public void setBeforeImage(String beforeImage) {
        this.beforeImage = beforeImage;
    }

    public String getAfterImage() {
        return afterImage;
    }

    public void setAfterImage(String afterImage) {
        this.afterImage = afterImage;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
