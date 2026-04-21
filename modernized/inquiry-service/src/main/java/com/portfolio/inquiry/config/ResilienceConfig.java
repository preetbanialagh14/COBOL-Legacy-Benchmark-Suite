package com.portfolio.inquiry.config;

import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;

import java.sql.SQLTransientException;
import java.time.Duration;

/**
 * Replaces the DB2 connection/retry logic in src/programs/online/DB2ONLN.cbl
 * and src/programs/online/DB2RECV.cbl.
 *
 * - DB2ONLN.cbl line 22: WS-MAX-CONNECTIONS = 100 &rarr; HikariCP
 *   maximumPoolSize=100 (configured in application.yml).
 * - DB2RECV.cbl line 20: WS-MAX-RETRIES = 3.
 * - DB2RECV.cbl line 21: WS-RETRY-INTERVAL = 2 seconds.
 */
@Configuration
public class ResilienceConfig {

    public static final String DB2_RECV_RETRY = "db2recv";

    @Bean
    public RetryRegistry retryRegistry() {
        RetryConfig config = RetryConfig.custom()
            .maxAttempts(3)
            .waitDuration(Duration.ofSeconds(2))
            .retryExceptions(DataAccessException.class, SQLTransientException.class)
            .build();
        RetryRegistry registry = RetryRegistry.ofDefaults();
        registry.retry(DB2_RECV_RETRY, config);
        return registry;
    }
}
