package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.entity.PortfolioMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for portfolio existence/lookup. Replaces the implicit
 * "does this portfolio exist" checks performed in {@code INQPORT.cbl} and
 * {@code INQHIST.cbl} before reading positions/history.
 */
@Repository
public interface PortfolioRepository extends JpaRepository<PortfolioMaster, String> {
}
