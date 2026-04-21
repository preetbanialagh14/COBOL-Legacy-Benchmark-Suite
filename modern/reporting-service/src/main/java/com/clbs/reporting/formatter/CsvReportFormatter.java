package com.clbs.reporting.formatter;

import com.clbs.reporting.dto.AuditReport;
import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.dto.StatisticsReport;
import com.opencsv.CSVWriter;

import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

/** Renders structured reports as CSV for data-export consumers. */
public final class CsvReportFormatter {

    public byte[] format(PositionReport report) {
        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{"portfolio_id", "description", "quantity",
                    "current_value", "previous_value", "change_pct"});
            for (PositionReport.PositionLine line : report.lines()) {
                writer.writeNext(new String[]{
                        nullSafe(line.portfolioId()),
                        nullSafe(line.description()),
                        toStr(line.quantity()),
                        toStr(line.currentValue()),
                        toStr(line.previousValue()),
                        toStr(line.changePct())
                });
            }
        } catch (java.io.IOException e) {
            throw new UncheckedFormatException("Failed to format CSV report", e);
        }
        return sw.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] format(AuditReport report) {
        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{"timestamp", "program", "type", "action",
                    "message"});
            for (AuditReport.AuditLine line : report.auditLines()) {
                writer.writeNext(new String[]{
                        line.timestamp() == null ? "" : line.timestamp().toString(),
                        nullSafe(line.program()),
                        line.type() == null ? "" : line.type().name(),
                        line.action() == null ? "" : line.action().name(),
                        nullSafe(line.message())
                });
            }
        } catch (java.io.IOException e) {
            throw new UncheckedFormatException("Failed to format CSV report", e);
        }
        return sw.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] format(StatisticsReport report) {
        StringWriter sw = new StringWriter();
        try (CSVWriter writer = new CSVWriter(sw)) {
            writer.writeNext(new String[]{"section", "metric", "value"});
            writer.writeNext(new String[]{"db2", "calls",
                    String.valueOf(report.db2().calls())});
            writer.writeNext(new String[]{"db2", "elapsed", toStr(report.db2().elapsed())});
            writer.writeNext(new String[]{"db2", "cpu", toStr(report.db2().cpu())});
            writer.writeNext(new String[]{"db2", "avg_response",
                    toStr(report.db2().avgResponse())});
            writer.writeNext(new String[]{"batch", "total",
                    String.valueOf(report.batch().totalJobs())});
            writer.writeNext(new String[]{"batch", "success",
                    String.valueOf(report.batch().successCount())});
            writer.writeNext(new String[]{"batch", "failed",
                    String.valueOf(report.batch().failedCount())});
            writer.writeNext(new String[]{"batch", "success_rate",
                    toStr(report.batch().successRate())});
        } catch (java.io.IOException e) {
            throw new UncheckedFormatException("Failed to format CSV report", e);
        }
        return sw.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private static String toStr(Object value) {
        return value == null ? "" : value.toString();
    }
}
