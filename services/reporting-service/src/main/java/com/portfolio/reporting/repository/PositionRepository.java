package com.portfolio.reporting.repository;

import com.portfolio.reporting.entity.Position;
import com.portfolio.reporting.entity.PositionId;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PositionRepository extends JpaRepository<Position, PositionId> {

    List<Position> findByPositionDate(LocalDate positionDate);

    List<Position> findByPortfolioId(String portfolioId);
}
