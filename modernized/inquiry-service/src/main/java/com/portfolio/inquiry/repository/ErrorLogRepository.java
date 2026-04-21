package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.ErrorLogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Backs ERRHNDL.cbl P200-LOG-ERROR (lines 63-83) INSERT INTO ERRLOG.
 */
@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLogEntry, Long> {
}
