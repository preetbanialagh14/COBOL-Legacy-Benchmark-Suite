package com.portfolio.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/** Translated from COBOL copybook BCHCTL.cpy. */
@Entity
@Table(name = "BATCH_CONTROL")
public class BatchControlRecord {

    @EmbeddedId
    private BatchKey id;

    @Column(name = "STATUS", length = 1)
    @Enumerated(EnumType.STRING)
    private BatchStatus status;

    @Column(name = "STEP_NAME", length = 8)
    private String stepName;

    @Column(name = "PROGRAM_NAME", length = 8)
    private String programName;

    @Column(name = "START_TIME")
    private LocalTime startTime;

    @Column(name = "END_TIME")
    private LocalTime endTime;

    @Column(name = "RETURN_CODE")
    private int returnCode;

    @Column(name = "ERROR_DESC", length = 80)
    private String errorDescription;

    @Column(name = "RESTART_COUNT")
    private int restartCount;

    public BatchControlRecord() {}

    public BatchKey getId() { return id; }
    public void setId(BatchKey id) { this.id = id; }

    public String getJobName() { return id == null ? null : id.getJobName(); }
    public LocalDate getProcessDate() { return id == null ? null : id.getProcessDate(); }
    public int getSequenceNo() { return id == null ? 0 : id.getSequenceNo(); }

    public BatchStatus getStatus() { return status; }
    public void setStatus(BatchStatus status) { this.status = status; }

    public String getStepName() { return stepName; }
    public void setStepName(String stepName) { this.stepName = stepName; }

    public String getProgramName() { return programName; }
    public void setProgramName(String programName) { this.programName = programName; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public int getReturnCode() { return returnCode; }
    public void setReturnCode(int returnCode) { this.returnCode = returnCode; }

    public String getErrorDescription() { return errorDescription; }
    public void setErrorDescription(String errorDescription) { this.errorDescription = errorDescription; }

    public int getRestartCount() { return restartCount; }
    public void setRestartCount(int restartCount) { this.restartCount = restartCount; }

    /** BCT-STATUS from BCHCTL.cpy: R=Ready, A=Active, W=Waiting, D=Done, E=Error. */
    public enum BatchStatus {
        READY("R"),
        ACTIVE("A"),
        WAITING("W"),
        DONE("D"),
        ERROR("E");

        private final String code;

        BatchStatus(String code) { this.code = code; }

        public String getCode() { return code; }

        public static BatchStatus fromCode(String code) {
            if (code == null) return null;
            for (BatchStatus s : values()) {
                if (s.code.equalsIgnoreCase(code.trim())) return s;
            }
            throw new IllegalArgumentException("Unknown batch status: " + code);
        }
    }

    @Embeddable
    public static class BatchKey implements Serializable {
        @Column(name = "JOB_NAME", length = 8, nullable = false)
        private String jobName;

        @Column(name = "PROCESS_DATE", nullable = false)
        private LocalDate processDate;

        @Column(name = "SEQUENCE_NO", nullable = false)
        private int sequenceNo;

        public BatchKey() {}

        public BatchKey(String jobName, LocalDate processDate, int sequenceNo) {
            this.jobName = jobName;
            this.processDate = processDate;
            this.sequenceNo = sequenceNo;
        }

        public String getJobName() { return jobName; }
        public void setJobName(String jobName) { this.jobName = jobName; }

        public LocalDate getProcessDate() { return processDate; }
        public void setProcessDate(LocalDate processDate) { this.processDate = processDate; }

        public int getSequenceNo() { return sequenceNo; }
        public void setSequenceNo(int sequenceNo) { this.sequenceNo = sequenceNo; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof BatchKey that)) return false;
            return sequenceNo == that.sequenceNo
                    && Objects.equals(jobName, that.jobName)
                    && Objects.equals(processDate, that.processDate);
        }

        @Override
        public int hashCode() { return Objects.hash(jobName, processDate, sequenceNo); }
    }
}
