package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.AuthRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Backs SECMGR.cbl P200-CHECK-AUTH (lines 78-101): the DB2 SELECT COUNT(*)
 * FROM AUTHFILE WHERE USER_ID = ? AND RESOURCE = ? AND ACCESS_TYPE = ?.
 */
@Repository
public interface AuthRepository extends JpaRepository<AuthRecord, Long> {

    long countByUserIdAndResourceAndAccessTypeAndGrantedTrue(
        String userId, String resource, String accessType);
}
