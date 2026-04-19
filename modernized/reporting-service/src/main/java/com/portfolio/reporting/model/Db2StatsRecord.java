package com.portfolio.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Derived from DB2STAT.cbl WS-STATS-RECORD for program DB2 statistics. */
@Entity
@Table(name = "DB2_STATISTICS")
public class Db2StatsRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "STATS_ID")
    private Long id;

    @Column(name = "PROGRAM_ID", length = 8, nullable = false)
    private String programId;

    @Column(name = "START_TIME", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "END_TIME")
    private LocalDateTime endTime;

    @Column(name = "ROWS_READ", nullable = false)
    private long rowsRead;

    @Column(name = "ROWS_INSERTED", nullable = false)
    private long rowsInserted;

    @Column(name = "ROWS_UPDATED", nullable = false)
    private long rowsUpdated;

    @Column(name = "ROWS_DELETED", nullable = false)
    private long rowsDeleted;

    @Column(name = "COMMITS", nullable = false)
    private long commits;

    @Column(name = "ROLLBACKS", nullable = false)
    private long rollbacks;

    /** CPU time consumed, seconds (2 decimals) per RPTSTA00 WS-DB2-CPU. */
    @Column(name = "CPU_TIME", precision = 18, scale = 2)
    private BigDecimal cpuTime;

    /** Elapsed time in seconds (2 decimals) per RPTSTA00 WS-DB2-ELAPSED. */
    @Column(name = "ELAPSED_TIME", precision = 18, scale = 2)
    private BigDecimal elapsedTime;

    /** Wait time in seconds per RPTSTA00 WS-DB2-WAIT. */
    @Column(name = "WAIT_TIME", precision = 18, scale = 2)
    private BigDecimal waitTime;

    /** Number of DB2 calls captured for this program run (RPTSTA00 WS-DB2-CALLS). */
    @Column(name = "CALL_COUNT")
    private long callCount;

    public Db2StatsRecord() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProgramId() { return programId; }
    public void setProgramId(String programId) { this.programId = programId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public long getRowsRead() { return rowsRead; }
    public void setRowsRead(long rowsRead) { this.rowsRead = rowsRead; }

    public long getRowsInserted() { return rowsInserted; }
    public void setRowsInserted(long rowsInserted) { this.rowsInserted = rowsInserted; }

    public long getRowsUpdated() { return rowsUpdated; }
    public void setRowsUpdated(long rowsUpdated) { this.rowsUpdated = rowsUpdated; }

    public long getRowsDeleted() { return rowsDeleted; }
    public void setRowsDeleted(long rowsDeleted) { this.rowsDeleted = rowsDeleted; }

    public long getCommits() { return commits; }
    public void setCommits(long commits) { this.commits = commits; }

    public long getRollbacks() { return rollbacks; }
    public void setRollbacks(long rollbacks) { this.rollbacks = rollbacks; }

    public BigDecimal getCpuTime() { return cpuTime; }
    public void setCpuTime(BigDecimal cpuTime) { this.cpuTime = cpuTime; }

    public BigDecimal getElapsedTime() { return elapsedTime; }
    public void setElapsedTime(BigDecimal elapsedTime) { this.elapsedTime = elapsedTime; }

    public BigDecimal getWaitTime() { return waitTime; }
    public void setWaitTime(BigDecimal waitTime) { this.waitTime = waitTime; }

    public long getCallCount() { return callCount; }
    public void setCallCount(long callCount) { this.callCount = callCount; }
}
