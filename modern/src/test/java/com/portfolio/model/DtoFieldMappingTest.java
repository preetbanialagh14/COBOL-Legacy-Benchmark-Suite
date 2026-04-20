package com.portfolio.model;

import com.portfolio.dto.batch.BatchControlRecord;
import com.portfolio.dto.batch.CheckpointControl;
import com.portfolio.dto.common.PortfolioRecord;
import com.portfolio.dto.common.ReturnHandling;
import com.portfolio.dto.common.TransactionRecord;
import com.portfolio.dto.common.ValidationResult;
import com.portfolio.model.enums.ClientType;
import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.enums.PortfolioStatus;
import com.portfolio.model.enums.TransactionStatus;
import com.portfolio.model.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DtoFieldMappingTest {

    @Test
    void portfolioRecordPreservesComp3AsBigDecimal() {
        PortfolioRecord record = PortfolioRecord.builder()
                .portfolioId("PORT0001")
                .accountNo("ACCT000001")
                .clientName("Test Client")
                .clientType(ClientType.INDIVIDUAL)
                .createDate(LocalDate.of(2024, 1, 1))
                .lastMaintDate(LocalDate.of(2024, 6, 1))
                .status(PortfolioStatus.ACTIVE)
                .totalValue(new BigDecimal("1234567.89"))
                .cashBalance(new BigDecimal("100.00"))
                .lastUser("USR00001")
                .lastTransDate(LocalDate.of(2024, 6, 1))
                .build();

        assertEquals("PORT0001", record.getPortfolioId());
        assertEquals(new BigDecimal("1234567.89"), record.getTotalValue());
        assertEquals(PortfolioStatus.ACTIVE, record.getStatus());
        assertEquals(ClientType.INDIVIDUAL, record.getClientType());
    }

    @Test
    void transactionRecordUsesEnumsAndTemporalTypes() {
        TransactionRecord record = TransactionRecord.builder()
                .transactionDate(LocalDate.of(2024, 5, 15))
                .transactionTime(LocalTime.of(9, 30, 0))
                .portfolioId("PORT0001")
                .sequenceNo("000001")
                .investmentId("AAPL000000")
                .type(TransactionType.BUY)
                .quantity(new BigDecimal("100.0000"))
                .price(new BigDecimal("150.2500"))
                .amount(new BigDecimal("15025.00"))
                .currency(CurrencyCode.USD)
                .status(TransactionStatus.DONE)
                .processUser("BATCH001")
                .build();

        assertEquals(TransactionType.BUY, record.getType());
        assertEquals(CurrencyCode.USD, record.getCurrency());
        assertEquals(TransactionStatus.DONE, record.getStatus());
        assertEquals(new BigDecimal("100.0000"), record.getQuantity());
    }

    @Test
    void validationResultDefaultsMatchCopybook() {
        ValidationResult result = ValidationResult.builder().build();
        assertEquals("PORT", result.getIdPrefix());
        assertEquals(new BigDecimal("-9999999999999.99"), result.getMinAmount());
        assertEquals(new BigDecimal("9999999999999.99"), result.getMaxAmount());
    }

    @Test
    void returnHandlingMaxRetriesDefaultsToThree() {
        ReturnHandling.ReturnActions actions = ReturnHandling.ReturnActions.builder().build();
        assertEquals(3, actions.getMaxRetries());
    }

    @Test
    void checkpointControlDefaultsMatchCopybook() {
        CheckpointControl checkpoint = CheckpointControl.builder().build();
        assertEquals(1000, checkpoint.getCommitFrequency());
        assertEquals(100, checkpoint.getMaxErrors());
        assertEquals(3, checkpoint.getMaxRestarts());
    }

    @Test
    void batchControlRecordExposesPrerequisiteList() {
        BatchControlRecord record = BatchControlRecord.builder().build();
        assertEquals(0, record.getPrerequisites().size());
        assertNull(record.getStatus());
    }
}
