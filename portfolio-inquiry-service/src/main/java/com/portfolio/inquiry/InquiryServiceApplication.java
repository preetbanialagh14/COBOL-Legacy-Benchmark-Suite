package com.portfolio.inquiry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the portfolio inquiry service.
 *
 * <p>This application replaces the COBOL online inquiry layer:
 * <ul>
 *   <li>{@code INQONLN.cbl} – CICS request router/security gate (now the REST controller + security filter).</li>
 *   <li>{@code INQPORT.cbl} – VSAM keyed read of current positions (now {@code PositionService}).</li>
 *   <li>{@code INQHIST.cbl} – DB2 cursor of transaction history (now {@code TransactionHistoryService}).</li>
 * </ul>
 */
@SpringBootApplication
public class InquiryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InquiryServiceApplication.class, args);
    }
}
