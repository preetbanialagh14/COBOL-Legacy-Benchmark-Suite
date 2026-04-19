package com.portfolio.reporting.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Maps the BATCH_CONTROL table (derived from BCHCTL.cpy).
 */
@Entity
@Table(name = "BATCH_CONTROL")
@IdClass(BatchJobRecordId.class)
public class BatchJobRecord {

    @Id
    @Column(name = "BCT_JOB_NAME", length = 8, nullable = false)
    private String jobName;

    @Id
    @Column(name = "BCT_PROCESS_DATE", length = 8, nullable = false)
    private String processDate;

    @Id
    @Column(name = "BCT_SEQUENCE_NO", nullable = false)
    private Integer sequenceNo;

    @Column(name = "BCT_STATUS", length = 1, nullable = false)
    private String status;

    @Column(name = "BCT_STEP_NAME", length = 8)
    private String stepName;

    @Column(name = "BCT_PROGRAM_NAME", length = 8)
    private String programName;

    @Column(name = "BCT_START_TIME", length = 8)
    private String startTime;

    @Column(name = "BCT_END_TIME", length = 8)
    private String endTime;

    @Column(name = "BCT_RETURN_CODE")
    private Integer returnCode;

    @Column(name = "BCT_ERROR_DESC", length = 80)
    private String errorDesc;

    @Column(name = "BCT_RESTART_COUNT", nullable = false)
    private int restartCount = 0;

    @Column(name = "BCT_ATTEMPT_TS")
    private LocalDateTime attemptTs;

    @Column(name = "BCT_COMPLETE_TS")
    private LocalDateTime completeTs;

    public BatchJobRecord() {
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getProcessDate() {
        return processDate;
    }

    public void setProcessDate(String processDate) {
        this.processDate = processDate;
    }

    public Integer getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(Integer sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStepName() {
        return stepName;
    }

    public void setStepName(String stepName) {
        this.stepName = stepName;
    }

    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getReturnCode() {
        return returnCode;
    }

    public void setReturnCode(Integer returnCode) {
        this.returnCode = returnCode;
    }

    public String getErrorDesc() {
        return errorDesc;
    }

    public void setErrorDesc(String errorDesc) {
        this.errorDesc = errorDesc;
    }

    public int getRestartCount() {
        return restartCount;
    }

    public void setRestartCount(int restartCount) {
        this.restartCount = restartCount;
    }

    public LocalDateTime getAttemptTs() {
        return attemptTs;
    }

    public void setAttemptTs(LocalDateTime attemptTs) {
        this.attemptTs = attemptTs;
    }

    public LocalDateTime getCompleteTs() {
        return completeTs;
    }

    public void setCompleteTs(LocalDateTime completeTs) {
        this.completeTs = completeTs;
    }
}
