package com.portfolio.model;

import com.portfolio.model.converters.CurrencyCodeConverter;
import com.portfolio.model.converters.TransactionStatusConverter;
import com.portfolio.model.converters.TransactionTypeConverter;
import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.enums.TransactionStatus;
import com.portfolio.model.enums.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** JPA entity for {@code TRANSACTION_HISTORY} from {@code db2-definitions.sql}. */
@Entity
@Table(name = "TRANSACTION_HISTORY")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistory {

    @Id
    @Column(name = "TRANSACTION_ID", length = 20, nullable = false)
    private String transactionId;

    @Column(name = "PORTFOLIO_ID", length = 8, nullable = false,
            insertable = false, updatable = false)
    private String portfolioId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PORTFOLIO_ID", referencedColumnName = "PORTFOLIO_ID", nullable = false)
    private PortfolioMaster portfolio;

    @Column(name = "TRANSACTION_DATE", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "TRANSACTION_TIME", nullable = false)
    private LocalTime transactionTime;

    @Column(name = "INVESTMENT_ID", length = 10, nullable = false)
    private String investmentId;

    @Convert(converter = TransactionTypeConverter.class)
    @Column(name = "TRANSACTION_TYPE", length = 2, nullable = false)
    private TransactionType transactionType;

    @Column(name = "QUANTITY", precision = 18, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(name = "PRICE", precision = 18, scale = 4, nullable = false)
    private BigDecimal price;

    @Column(name = "AMOUNT", precision = 18, scale = 2, nullable = false)
    private BigDecimal amount;

    @Convert(converter = CurrencyCodeConverter.class)
    @Column(name = "CURRENCY_CODE", length = 3, nullable = false)
    private CurrencyCode currencyCode;

    @Convert(converter = TransactionStatusConverter.class)
    @Column(name = "STATUS", length = 1, nullable = false)
    private TransactionStatus status;

    @Column(name = "PROCESS_DATE", nullable = false)
    private LocalDateTime processDate;

    @Column(name = "PROCESS_USER", length = 8, nullable = false)
    private String processUser;
}
