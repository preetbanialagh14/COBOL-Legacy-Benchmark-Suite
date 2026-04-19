package com.portfolio.reporting.repository;

import com.portfolio.reporting.entity.ErrorLogEntry;
import com.portfolio.reporting.entity.ErrorLogEntryId;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLogEntry, ErrorLogEntryId> {

    List<ErrorLogEntry> findByProcessDateBetween(LocalDate startDate, LocalDate endDate);

    List<ErrorLogEntry> findByErrorSeverityGreaterThanEqual(int severity);
}
