package com.clbs.reporting.formatter;

/**
 * Strategy that formats a structured report DTO into a particular output wire
 * representation (JSON, CSV, PDF, legacy 132-char text). Parameterised on the
 * DTO type so that {@code PositionReport}, {@code AuditReport}, and
 * {@code StatisticsReport} can share the same set of formatter implementations.
 */
public interface ReportFormatter<T> {

    ReportFormat format();

    byte[] format(T report);
}
