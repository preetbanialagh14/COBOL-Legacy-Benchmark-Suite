package com.portfolio.inquiry.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Mirrors the DB2 connection pool concerns in
 * src/programs/online/DB2ONLN.cbl. Actual pool sizing is configured via
 * application.yml (spring.datasource.hikari.maximum-pool-size).
 *
 * Matches DB2RECV.cbl P200-RECOVER-TRANSACTION (lines 111-122) through
 * Spring's declarative @Transactional rollback semantics.
 */
@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.portfolio.inquiry.repository")
public class DatabaseConfig {
}
