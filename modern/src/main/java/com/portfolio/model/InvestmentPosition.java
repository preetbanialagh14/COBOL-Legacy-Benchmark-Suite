package com.portfolio.model;

import com.portfolio.model.converters.CurrencyCodeConverter;
import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.keys.InvestmentPositionKey;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** JPA entity for {@code INVESTMENT_POSITIONS} from {@code db2-definitions.sql}. */
@Entity
@Table(name = "INVESTMENT_POSITIONS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentPosition {

    @EmbeddedId
    private InvestmentPositionKey id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PORTFOLIO_ID", referencedColumnName = "PORTFOLIO_ID",
            insertable = false, updatable = false)
    private PortfolioMaster portfolio;

    @Column(name = "QUANTITY", precision = 18, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(name = "COST_BASIS", precision = 18, scale = 2, nullable = false)
    private BigDecimal costBasis;

    @Column(name = "MARKET_VALUE", precision = 18, scale = 2, nullable = false)
    private BigDecimal marketValue;

    @Convert(converter = CurrencyCodeConverter.class)
    @Column(name = "CURRENCY_CODE", length = 3, nullable = false)
    private CurrencyCode currencyCode;

    @Column(name = "LAST_MAINT_DATE", nullable = false)
    private LocalDateTime lastMaintDate;

    @Column(name = "LAST_MAINT_USER", length = 8, nullable = false)
    private String lastMaintUser;
}
