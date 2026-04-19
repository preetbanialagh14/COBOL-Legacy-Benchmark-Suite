package com.portfolio.reporting.repository;

import com.portfolio.reporting.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionRecord, String> {

    List<TransactionRecord> findByTransactionDate(LocalDate date);

    List<TransactionRecord> findByTransactionDateBetween(LocalDate start, LocalDate end);

    List<TransactionRecord> findByPortfolioId(String portfolioId);
}
