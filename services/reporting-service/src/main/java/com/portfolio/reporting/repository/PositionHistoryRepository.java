package com.portfolio.reporting.repository;

import com.portfolio.reporting.entity.PositionHistory;
import com.portfolio.reporting.entity.PositionHistoryId;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PositionHistoryRepository
        extends JpaRepository<PositionHistory, PositionHistoryId> {

    List<PositionHistory> findByTransDateBetween(LocalDate startDate, LocalDate endDate);
}
