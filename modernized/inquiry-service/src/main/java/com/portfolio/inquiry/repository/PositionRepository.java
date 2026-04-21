package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.PositionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Replaces the VSAM POSFILE keyed READ in INQPORT.cbl P200-GET-POSITION
 * (lines 68-84).
 */
@Repository
public interface PositionRepository
    extends JpaRepository<PositionRecord, PositionRecord.PositionKey> {

    List<PositionRecord> findByAccountNoOrderByPositionDateDesc(String accountNo);
}
