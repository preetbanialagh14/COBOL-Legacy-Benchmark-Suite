package com.portfolio.reporting.repository;

import com.portfolio.reporting.model.PositionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PositionRepository extends JpaRepository<PositionRecord, PositionRecord.PositionKey> {

    @Query("select p from PositionRecord p where p.id.positionDate = :date")
    List<PositionRecord> findAllByPositionDate(@Param("date") LocalDate date);

    @Query("select p from PositionRecord p where p.id.portfolioId = :portfolioId")
    List<PositionRecord> findByPortfolioId(@Param("portfolioId") String portfolioId);

    @Query("""
            select p.marketValue from PositionRecord p
             where p.id.portfolioId = :portfolioId
               and p.id.investmentId = :investmentId
               and p.id.positionDate < :date
             order by p.id.positionDate desc
            """)
    List<BigDecimal> findPreviousMarketValues(@Param("portfolioId") String portfolioId,
                                              @Param("investmentId") String investmentId,
                                              @Param("date") LocalDate date);

    default Optional<BigDecimal> findMostRecentPreviousMarketValue(String portfolioId,
                                                                   String investmentId,
                                                                   LocalDate date) {
        List<BigDecimal> results = findPreviousMarketValues(portfolioId, investmentId, date);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
}
