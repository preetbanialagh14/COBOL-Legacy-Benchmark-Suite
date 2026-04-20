package com.portfolio.model;

import com.portfolio.model.enums.AuditAction;
import com.portfolio.model.enums.CheckpointPhase;
import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.enums.PortfolioStatus;
import com.portfolio.model.enums.TransactionStatus;
import com.portfolio.model.enums.TransactionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnumMappingTest {

    @Test
    void transactionTypeCodesMatchCopybook() {
        assertEquals("BU", TransactionType.BUY.getCode());
        assertEquals("SL", TransactionType.SELL.getCode());
        assertEquals("TR", TransactionType.TRANSFER.getCode());
        assertEquals("FE", TransactionType.FEE.getCode());
    }

    @Test
    void transactionTypeRoundTrips() {
        for (TransactionType type : TransactionType.values()) {
            assertEquals(type, TransactionType.fromCode(type.getCode()));
        }
    }

    @Test
    void transactionStatusCodesMatchCopybook() {
        assertEquals("P", TransactionStatus.PENDING.getCode());
        assertEquals("D", TransactionStatus.DONE.getCode());
        assertEquals("F", TransactionStatus.FAILED.getCode());
        assertEquals("R", TransactionStatus.REVERSED.getCode());
    }

    @Test
    void portfolioStatusCodesMatchCopybook() {
        assertEquals("A", PortfolioStatus.ACTIVE.getCode());
        assertEquals("C", PortfolioStatus.CLOSED.getCode());
        assertEquals("S", PortfolioStatus.SUSPENDED.getCode());
    }

    @Test
    void auditActionCodesArePaddedToEightChars() {
        for (AuditAction action : AuditAction.values()) {
            assertEquals(8, action.getCode().length(),
                    "AUD-ACTION codes must be 8-char padded: " + action);
        }
        assertEquals("SHUTDOWN", AuditAction.SHUTDOWN.getCode());
        assertEquals("INQUIRE ", AuditAction.INQUIRE.getCode());
    }

    @Test
    void checkpointPhaseUsesNumericCodes() {
        assertEquals("00", CheckpointPhase.INIT.getCode());
        assertEquals("40", CheckpointPhase.TERMINATE.getCode());
    }

    @Test
    void currencyCodesArePreserved() {
        assertEquals("USD", CurrencyCode.USD.getCode());
        assertEquals(CurrencyCode.EUR, CurrencyCode.fromCode("EUR"));
    }

    @Test
    void fromCodeHandlesNull() {
        assertNull(TransactionType.fromCode(null));
    }

    @Test
    void fromCodeRejectsUnknown() {
        assertThrows(IllegalArgumentException.class, () -> TransactionType.fromCode("ZZ"));
    }
}
