package com.portfolio.reporting.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite key for {@link BatchJobRecord} from BCHCTL.cpy:
 * (jobName, processDate, sequenceNo).
 */
public class BatchJobRecordId implements Serializable {

    private String jobName;
    private String processDate;
    private Integer sequenceNo;

    public BatchJobRecordId() {
    }

    public BatchJobRecordId(String jobName, String processDate, Integer sequenceNo) {
        this.jobName = jobName;
        this.processDate = processDate;
        this.sequenceNo = sequenceNo;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BatchJobRecordId that)) {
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
