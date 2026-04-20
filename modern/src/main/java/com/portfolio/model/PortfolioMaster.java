package com.portfolio.model;

import com.portfolio.model.converters.CurrencyCodeConverter;
import com.portfolio.model.converters.PortfolioStatusConverter;
import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.enums.PortfolioStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** JPA entity for {@code PORTFOLIO_MASTER} from {@code db2-definitions.sql}. */
@Entity
@Table(name = "PORTFOLIO_MASTER")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioMaster {

    @Id
    @Column(name = "PORTFOLIO_ID", length = 8, nullable = false)
    private String portfolioId;

    @Column(name = "ACCOUNT_TYPE", length = 2, nullable = false)
    private String accountType;

    @Column(name = "BRANCH_ID", length = 2, nullable = false)
    private String branchId;

    @Column(name = "CLIENT_ID", length = 10, nullable = false)
    private String clientId;

    @Column(name = "PORTFOLIO_NAME", length = 50, nullable = false)
    private String portfolioName;

    @Convert(converter = CurrencyCodeConverter.class)
    @Column(name = "CURRENCY_CODE", length = 3, nullable = false)
    private CurrencyCode currencyCode;

    @Column(name = "RISK_LEVEL", length = 1, nullable = false)
    private String riskLevel;

    @Convert(converter = PortfolioStatusConverter.class)
    @Column(name = "STATUS", length = 1, nullable = false)
    private PortfolioStatus status;

    @Column(name = "OPEN_DATE", nullable = false)
    private LocalDate openDate;

    @Column(name = "CLOSE_DATE")
    private LocalDate closeDate;

    @Column(name = "LAST_MAINT_DATE", nullable = false)
    private LocalDateTime lastMaintDate;

    @Column(name = "LAST_MAINT_USER", length = 8, nullable = false)
    private String lastMaintUser;
}
