package com.clbs.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * JPA entity for the {@code batch_statistics} table, translated from
 * {@code BCHCTL.cpy}.
 */
@Entity
@Table(name = "batch_statistics")
@IdClass(BatchStatisticsRecord.BatchKey.class)
public class BatchStatisticsRecord {

    @Id
    @Column(name = "job_name", length = 8, nullable = false)
    private String jobName;

    @Id
    @Column(name = "process_date", nullable = false)
    private LocalDate processDate;

    @Id
    @Column(name = "sequence_no", nullable = false)
    private Integer sequenceNo;

    @Column(name = "status", length = 1)
    @Convert(converter = BatchStatusConverter.class)
    private BatchStatus status;

    @Column(name = "program_name", length = 8)
    private String programName;

    @Column(name = "start_time")
    private Instant startTime;

    @Column(name = "end_time")
    private Instant endTime;

    @Column(name = "return_code")
    private Integer returnCode;

    @Column(name = "restart_count")
    private Integer restartCount;

    public BatchStatisticsRecord() {
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public LocalDate getProcessDate() {
        return processDate;
    }

    public void setProcessDate(LocalDate processDate) {
        this.processDate = processDate;
    }

    public Integer getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(Integer sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public BatchStatus getStatus() {
        return status;
    }

    public void setStatus(BatchStatus status) {
        this.status = status;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public Integer getReturnCode() {
        return returnCode;
    }

    public void setReturnCode(Integer returnCode) {
        this.returnCode = returnCode;
    }

    public Integer getRestartCount() {
        return restartCount;
    }

    public void setRestartCount(Integer restartCount) {
        this.restartCount = restartCount;
    }

    /** Composite primary key matching the COBOL {@code BCT-KEY} structure. */
    public static class BatchKey implements Serializable {
        private String jobName;
        private LocalDate processDate;
        private Integer sequenceNo;

        public BatchKey() {
        }

        public BatchKey(String jobName, LocalDate processDate, Integer sequenceNo) {
            this.jobName = jobName;
            this.processDate = processDate;
            this.sequenceNo = sequenceNo;
        }

        public String getJobName() {
            return jobName;
        }

        public LocalDate getProcessDate() {
            return processDate;
        }

        public Integer getSequenceNo() {
            return sequenceNo;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof BatchKey that)) {
                return false;
            }
            return Objects.equals(jobName, that.jobName)
                    && Objects.equals(processDate, that.processDate)
                    && Objects.equals(sequenceNo, that.sequenceNo);
        }

        @Override
        public int hashCode() {
            return Objects.hash(jobName, processDate, sequenceNo);
        }
    }
}
