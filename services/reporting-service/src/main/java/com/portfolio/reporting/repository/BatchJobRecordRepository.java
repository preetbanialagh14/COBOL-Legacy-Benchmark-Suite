package com.portfolio.reporting.repository;

import com.portfolio.reporting.entity.BatchJobRecord;
import com.portfolio.reporting.entity.BatchJobRecordId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BatchJobRecordRepository
        extends JpaRepository<BatchJobRecord, BatchJobRecordId> {

    List<BatchJobRecord> findByProcessDate(String processDate);

    List<BatchJobRecord> findByStatus(String status);
}
