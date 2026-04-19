package com.portfolio.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;

/** Translated from COBOL copybook ERRHAND.cpy (ERR-MESSAGE structure). */
@Entity
@Table(name = "ERROR_LOG")
public class ErrorRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ERROR_ID")
    private Long id;

    @Column(name = "ERROR_DATE", nullable = false)
    private LocalDate errorDate;

    @Column(name = "ERROR_TIME", nullable = false)
    private LocalTime errorTime;

    @Column(name = "PROGRAM", length = 8)
    private String program;

    /** ERR-CATEGORY: VS=VSAM, VL=Validation, PR=Processing, SY=System. */
    @Column(name = "CATEGORY", length = 2)
    private String category;

    @Column(name = "ERROR_CODE", length = 4)
    private String errorCode;

    /** ERR-SEVERITY: 0=Success, 4=Warning, 8=Error, 12=Severe, 16=Terminal. */
    @Column(name = "SEVERITY")
    private int severity;

    @Column(name = "ERROR_TEXT", length = 80)
    private String errorText;

    @Column(name = "ERROR_DETAILS", length = 256)
    private String errorDetails;

    public ErrorRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getErrorDate() { return errorDate; }
    public void setErrorDate(LocalDate errorDate) { this.errorDate = errorDate; }

    public LocalTime getErrorTime() { return errorTime; }
    public void setErrorTime(LocalTime errorTime) { this.errorTime = errorTime; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

    public int getSeverity() { return severity; }
    public void setSeverity(int severity) { this.severity = severity; }

    public String getErrorText() { return errorText; }
    public void setErrorText(String errorText) { this.errorText = errorText; }

    public String getErrorDetails() { return errorDetails; }
    public void setErrorDetails(String errorDetails) { this.errorDetails = errorDetails; }

    /** Severity constants mirroring ERRHAND.cpy ERR-RETURN-CODES. */
    public static final int SEVERITY_SUCCESS = 0;
    public static final int SEVERITY_WARNING = 4;
    public static final int SEVERITY_ERROR = 8;
    public static final int SEVERITY_SEVERE = 12;
    public static final int SEVERITY_TERMINAL = 16;
}
