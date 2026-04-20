package com.portfolio.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;

/**
 * Replaces the legacy COBOL routines in {@code src/copybook/db2/DBPROC.cpy}:
 * {@code CONNECT-TO-DB2}, {@code DISCONNECT-FROM-DB2}, {@code DB2-ERROR-ROUTINE}
 * and {@code CHECK-SQL-STATUS}. Spring manages connection lifecycles via
 * HikariCP; the retry configuration below mirrors the {@code DB2-MAX-RETRIES}
 * (default 3) and {@code DB2-RETRY-WAIT} (default 100 ms) constants.
 */
@Configuration
@EnableConfigurationProperties(DataSourceConfig.PortfolioDb2Properties.class)
public class DataSourceConfig {

    private final PortfolioDb2Properties db2Properties;

    public DataSourceConfig(PortfolioDb2Properties db2Properties) {
        this.db2Properties = db2Properties;
    }

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource")
    public DataSourceProperties dataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    @Primary
    @ConfigurationProperties("spring.datasource.hikari")
    public HikariConfig hikariConfig() {
        HikariConfig config = new HikariConfig();
        config.setPoolName("PortfolioHikariCP");
        return config;
    }

    @Bean
    @Primary
    public DataSource dataSource(DataSourceProperties props, HikariConfig hikariConfig) {
        HikariDataSource ds = DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .driverClassName(props.getDriverClassName())
                .url(props.getUrl())
                .username(props.getUsername())
                .password(props.getPassword())
                .build();
        applyHikariOverrides(ds, hikariConfig);
        return ds;
    }

    private void applyHikariOverrides(HikariDataSource ds, HikariConfig cfg) {
        if (cfg.getMaximumPoolSize() > 0) {
            ds.setMaximumPoolSize(cfg.getMaximumPoolSize());
        }
        if (cfg.getMinimumIdle() >= 0) {
            ds.setMinimumIdle(cfg.getMinimumIdle());
        }
        if (cfg.getConnectionTimeout() > 0) {
            ds.setConnectionTimeout(cfg.getConnectionTimeout());
        }
        if (cfg.getIdleTimeout() > 0) {
            ds.setIdleTimeout(cfg.getIdleTimeout());
        }
        if (cfg.getMaxLifetime() > 0) {
            ds.setMaxLifetime(cfg.getMaxLifetime());
        }
        if (cfg.getPoolName() != null) {
            ds.setPoolName(cfg.getPoolName());
        }
    }

    public int getMaxRetries() {
        return db2Properties.getMaxRetries();
    }

    public long getRetryWaitMs() {
        return db2Properties.getRetryWaitMs();
    }

    /** Matches DB2-MAX-RETRIES / DB2-RETRY-WAIT from DBPROC.cpy. */
    @ConfigurationProperties(prefix = "portfolio.db2")
    public static class PortfolioDb2Properties {
        private int maxRetries = 3;
        private long retryWaitMs = 100L;

        public int getMaxRetries() {
            return maxRetries;
        }

        public void setMaxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
        }

        public long getRetryWaitMs() {
            return retryWaitMs;
        }

        public void setRetryWaitMs(long retryWaitMs) {
            this.retryWaitMs = retryWaitMs;
        }
    }

    public static class DataSourceProperties {
        private String url;
        private String username;
        private String password;
        private String driverClassName;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getDriverClassName() {
            return driverClassName;
        }

        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }
    }
}
