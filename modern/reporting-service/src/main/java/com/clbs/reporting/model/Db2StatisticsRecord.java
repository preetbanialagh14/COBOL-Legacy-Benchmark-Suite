package com.clbs.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * JPA entity for the {@code db2_statistics} table, translated from
 * {@code DB2STAT.cbl}.
 */
@Entity
@Table(name = "db2_statistics")
@IdClass(Db2StatisticsRecord.Db2Key.class)
public class Db2StatisticsRecord {

    @Id
    @Column(name = "program_id", length = 8, nullable = false)
    private String programId;

    @Id
    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time")
    private Instant endTime;

    @Column(name = "rows_read")
    private Integer rowsRead;

    @Column(name = "rows_inserted")
    private Integer rowsInserted;

    @Column(name = "rows_updated")
    private Integer rowsUpdated;

    @Column(name = "rows_deleted")
    private Integer rowsDeleted;

    @Column(name = "commits")
    private Integer commits;

    @Column(name = "rollbacks")
    private Integer rollbacks;

    @Column(name = "cpu_time", precision = 11, scale = 2)
    private BigDecimal cpuTime;

    @Column(name = "elapsed_time", precision = 11, scale = 2)
    private BigDecimal elapsedTime;

    public Db2StatisticsRecord() {
    }

    public String getProgramId() {
        return programId;
    }

    public void setProgramId(String programId) {
        this.programId = programId;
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

    public Integer getRowsRead() {
        return rowsRead;
    }

    public void setRowsRead(Integer rowsRead) {
        this.rowsRead = rowsRead;
    }

    public Integer getRowsInserted() {
        return rowsInserted;
    }

    public void setRowsInserted(Integer rowsInserted) {
        this.rowsInserted = rowsInserted;
    }

    public Integer getRowsUpdated() {
        return rowsUpdated;
    }

    public void setRowsUpdated(Integer rowsUpdated) {
        this.rowsUpdated = rowsUpdated;
    }

    public Integer getRowsDeleted() {
        return rowsDeleted;
    }

    public void setRowsDeleted(Integer rowsDeleted) {
        this.rowsDeleted = rowsDeleted;
    }

    public Integer getCommits() {
        return commits;
    }

    public void setCommits(Integer commits) {
        this.commits = commits;
    }

    public Integer getRollbacks() {
        return rollbacks;
    }

    public void setRollbacks(Integer rollbacks) {
        this.rollbacks = rollbacks;
    }

    public BigDecimal getCpuTime() {
        return cpuTime;
    }

    public void setCpuTime(BigDecimal cpuTime) {
        this.cpuTime = cpuTime;
    }

    public BigDecimal getElapsedTime() {
        return elapsedTime;
    }

    public void setElapsedTime(BigDecimal elapsedTime) {
        this.elapsedTime = elapsedTime;
    }

    /** Composite primary key for {@code db2_statistics}. */
    public static class Db2Key implements Serializable {
        private String programId;
        private Instant startTime;

        public Db2Key() {
        }

        public Db2Key(String programId, Instant startTime) {
            this.programId = programId;
            this.startTime = startTime;
        }

        public String getProgramId() {
            return programId;
        }

        public Instant getStartTime() {
            return startTime;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Db2Key that)) {
                return false;
            }
            return Objects.equals(programId, that.programId)
                    && Objects.equals(startTime, that.startTime);
        }

        @Override
        public int hashCode() {
            return Objects.hash(programId, startTime);
        }
    }
}
