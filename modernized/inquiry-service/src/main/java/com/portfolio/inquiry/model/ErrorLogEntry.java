package com.portfolio.inquiry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Maps the ERRLOG INSERT performed by ERRHNDL.cbl P200-LOG-ERROR
 * (lines 63-83) combined with the DB2 ERRLOG layout (ERRLOG.sql lines 15-26).
 */
@Entity
@Table(name = "errlog")
public class ErrorLogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "error_timestamp", nullable = false)
    private LocalDateTime errorTimestamp;

    @Column(name = "program_id", length = 32, nullable = false)
    private String programId;

    @Column(name = "paragraph", length = 50)
    private String paragraph;

    @Column(name = "sqlcode")
    private Integer sqlcode;

    @Column(name = "cics_resp")
    private Integer cicsResp;

    @Column(name = "severity", length = 1, nullable = false)
    private String severity;

    @Column(name = "message", length = 500, nullable = false)
    private String message;

    @Column(name = "trace_id", length = 64, nullable = false)
    private String traceId;

    @Column(name = "process_date", nullable = false)
    private LocalDate processDate;

    @Column(name = "process_time", nullable = false)
    private LocalTime processTime;

    @Column(name = "user_id", length = 64)
    private String userId;

    @Column(name = "additional_info", length = 500)
    private String additionalInfo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getErrorTimestamp() {
        return errorTimestamp;
    }

    public void setErrorTimestamp(LocalDateTime errorTimestamp) {
        this.errorTimestamp = errorTimestamp;
    }

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
    }

    public String getParagraph() {
        return paragraph;
    }

    public void setParagraph(String paragraph) {
        this.paragraph = paragraph;
    }

    public Integer getSqlcode() {
        return sqlcode;
    }

    public void setSqlcode(Integer sqlcode) {
        this.sqlcode = sqlcode;
    }

    public Integer getCicsResp() {
        return cicsResp;
    }

    public void setCicsResp(Integer cicsResp) {
        this.cicsResp = cicsResp;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public LocalDate getProcessDate() {
        return processDate;
    }

    public void setProcessDate(LocalDate processDate) {
        this.processDate = processDate;
    }

    public LocalTime getProcessTime() {
        return processTime;
    }

    public void setProcessTime(LocalTime processTime) {
        this.processTime = processTime;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }
}
