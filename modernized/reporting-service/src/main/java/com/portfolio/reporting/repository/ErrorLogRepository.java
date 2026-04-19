package com.portfolio.reporting.repository;

import com.portfolio.reporting.model.ErrorRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorRecord, Long> {

    List<ErrorRecord> findByErrorDateBetween(LocalDate start, LocalDate end);

    List<ErrorRecord> findByErrorDate(LocalDate date);

    long countByCategory(String category);

    long countBySeverity(int severity);
}
