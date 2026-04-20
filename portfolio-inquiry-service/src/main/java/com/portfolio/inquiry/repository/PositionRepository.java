package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.entity.InvestmentPosition;
import com.portfolio.inquiry.model.entity.InvestmentPositionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Replaces the VSAM keyed read performed by {@code INQPORT.cbl}
 * (see {@code P200-GET-POSITION}, lines 68-84) – "EXEC CICS READ FILE('POSFILE')
 * RIDFLD(POSITION-ACCOUNT)" is now expressed as Spring Data JPA queries.
 */
@Repository
public interface PositionRepository extends JpaRepository<InvestmentPosition, InvestmentPositionId> {

    /**
     * Replaces the keyed VSAM read by portfolio id in
     * {@code INQPORT.cbl P200-GET-POSITION}.
     */
    List<InvestmentPosition> findByPortfolioId(String portfolioId);

    /**
     * Filtered lookup by portfolio + investment id.
     */
    List<InvestmentPosition> findByPortfolioIdAndInvestmentId(String portfolioId, String investmentId);

    /**
     * Returns only positions whose status is {@code 'A'} (active) – mirrors the
     * {@code POS-STATUS-ACTIVE} 88-level in {@code POSREC.cpy} (line 17).
     */
    List<InvestmentPosition> findByPortfolioIdAndPosStatus(String portfolioId, String posStatus);

    /**
     * Convenience wrapper around {@link #findByPortfolioIdAndPosStatus(String, String)}
     * for the active-only case.
     */
    default List<InvestmentPosition> findByPortfolioIdAndPosStatusActive(String portfolioId) {
        return findByPortfolioIdAndPosStatus(portfolioId, "A");
    }
}
