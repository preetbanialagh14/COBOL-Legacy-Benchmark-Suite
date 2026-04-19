package com.portfolio.reporting.repository;

import com.portfolio.reporting.model.Db2StatsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface Db2StatsRepository extends JpaRepository<Db2StatsRecord, Long> {

    List<Db2StatsRecord> findByProgramId(String programId);

    List<Db2StatsRecord> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
}
