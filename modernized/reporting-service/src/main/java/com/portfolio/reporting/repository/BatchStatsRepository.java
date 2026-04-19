package com.portfolio.reporting.repository;

import com.portfolio.reporting.model.BatchControlRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BatchStatsRepository
        extends JpaRepository<BatchControlRecord, BatchControlRecord.BatchKey> {

    @Query("select b from BatchControlRecord b where b.id.processDate = :date")
    List<BatchControlRecord> findByProcessDate(@Param("date") LocalDate date);

    @Query("""
            select b from BatchControlRecord b
             where b.id.processDate between :start and :end
            """)
    List<BatchControlRecord> findByProcessDateBetween(@Param("start") LocalDate start,
                                                      @Param("end") LocalDate end);

    @Query("""
            select count(b) from BatchControlRecord b
             where b.id.processDate = :date and b.status = :status
            """)
    long countByProcessDateAndStatus(@Param("date") LocalDate date,
                                     @Param("status") BatchControlRecord.BatchStatus status);
}
