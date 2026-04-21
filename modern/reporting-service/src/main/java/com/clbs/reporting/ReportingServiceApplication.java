package com.clbs.reporting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Modern reporting microservice that replaces the following COBOL batch programs:
 * <ul>
 *   <li>{@code RPTPOS00} &mdash; Daily Position Report (see
 *       {@code src/programs/batch/RPTPOS00.cbl})</li>
 *   <li>{@code RPTAUD00} &mdash; Audit Report (see {@code src/programs/batch/RPTAUD00.cbl})</li>
 *   <li>{@code RPTSTA00} &mdash; Statistics Report (see
 *       {@code src/programs/batch/RPTSTA00.cbl})</li>
 * </ul>
 */
@SpringBootApplication
@EnableScheduling
public class ReportingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReportingServiceApplication.class, args);
    }
}
