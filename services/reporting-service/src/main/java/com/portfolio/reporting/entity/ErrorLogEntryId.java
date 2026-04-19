package com.portfolio.reporting.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Composite key for {@link ErrorLogEntry} matching ERRLOG_PK
 * (ERROR_TIMESTAMP, PROGRAM_ID).
 */
public class ErrorLogEntryId implements Serializable {

    private LocalDateTime errorTimestamp;
    private String programId;

    public ErrorLogEntryId() {
    }

    public ErrorLogEntryId(LocalDateTime errorTimestamp, String programId) {
        this.errorTimestamp = errorTimestamp;
        this.programId = programId;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ErrorLogEntryId that)) {
            return false;
        }
        return Objects.equals(errorTimestamp, that.errorTimestamp)
                && Objects.equals(programId, that.programId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(errorTimestamp, programId);
    }
}
