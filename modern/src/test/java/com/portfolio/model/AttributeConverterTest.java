package com.portfolio.model;

import com.portfolio.model.converters.AuditActionConverter;
import com.portfolio.model.converters.CurrencyCodeConverter;
import com.portfolio.model.converters.PortfolioStatusConverter;
import com.portfolio.model.converters.TransactionTypeConverter;
import com.portfolio.model.enums.AuditAction;
import com.portfolio.model.enums.CurrencyCode;
import com.portfolio.model.enums.PortfolioStatus;
import com.portfolio.model.enums.TransactionType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AttributeConverterTest {

    @Test
    void transactionTypeConverterRoundTrips() {
        TransactionTypeConverter converter = new TransactionTypeConverter();
        assertEquals("BU", converter.convertToDatabaseColumn(TransactionType.BUY));
        assertEquals(TransactionType.SELL, converter.convertToEntityAttribute("SL"));
    }

    @Test
    void portfolioStatusConverterRoundTrips() {
        PortfolioStatusConverter converter = new PortfolioStatusConverter();
        assertEquals("S", converter.convertToDatabaseColumn(PortfolioStatus.SUSPENDED));
        assertEquals(PortfolioStatus.CLOSED, converter.convertToEntityAttribute("C"));
    }

    @Test
    void currencyCodeConverterRoundTrips() {
        CurrencyCodeConverter converter = new CurrencyCodeConverter();
        assertEquals("JPY", converter.convertToDatabaseColumn(CurrencyCode.JPY));
        assertEquals(CurrencyCode.CAD, converter.convertToEntityAttribute("CAD"));
    }

    @Test
    void auditActionConverterPreservesPaddedCode() {
        AuditActionConverter converter = new AuditActionConverter();
        assertEquals("SHUTDOWN", converter.convertToDatabaseColumn(AuditAction.SHUTDOWN));
        assertEquals(AuditAction.INQUIRE, converter.convertToEntityAttribute("INQUIRE "));
    }

    @Test
    void nullsPassThrough() {
        TransactionTypeConverter converter = new TransactionTypeConverter();
        assertNull(converter.convertToDatabaseColumn(null));
        assertNull(converter.convertToEntityAttribute(null));
    }

    @Test
    void unknownCodeThrows() {
        TransactionTypeConverter converter = new TransactionTypeConverter();
        assertThrows(IllegalArgumentException.class,
                () -> converter.convertToEntityAttribute("ZZ"));
    }
}
