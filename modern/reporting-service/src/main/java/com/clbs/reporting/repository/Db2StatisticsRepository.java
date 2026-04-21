package com.clbs.reporting.repository;

import com.clbs.reporting.model.Db2StatisticsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Replaces the sequential read of {@code DB2-STATS} in {@code RPTSTA00.cbl}. */
@Repository
public interface Db2StatisticsRepository
        extends JpaRepository<Db2StatisticsRecord, Db2StatisticsRecord.Db2Key> {

    List<Db2StatisticsRecord> findAllByStartTimeBetweenOrderByProgramIdAscStartTimeAsc(
            Instant from, Instant to);

    @Query("""
            SELECT COALESCE(SUM(d.rowsRead + d.rowsInserted + d.rowsUpdated + d.rowsDeleted), 0) AS calls,
                   COALESCE(SUM(d.elapsedTime), 0) AS elapsed,
                   COALESCE(SUM(d.cpuTime), 0) AS cpu
            FROM Db2StatisticsRecord d
            WHERE d.startTime BETWEEN :from AND :to
            """)
    Db2Summary summarize(@Param("from") Instant from, @Param("to") Instant to);

    /** Projection for the DB2 section of {@code RPTSTA00}. */
    interface Db2Summary {
        Long getCalls();

        BigDecimal getElapsed();

        BigDecimal getCpu();
    }
}
