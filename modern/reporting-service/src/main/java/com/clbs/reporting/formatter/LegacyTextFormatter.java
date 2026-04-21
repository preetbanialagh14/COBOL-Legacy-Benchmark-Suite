package com.clbs.reporting.formatter;

import com.clbs.reporting.dto.AuditReport;
import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.dto.StatisticsReport;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

/**
 * Formats reports in the legacy 132-character fixed-width layout used by the
 * COBOL programs ({@code PIC X(132)} report records).
 *
 * <p>The implementation faithfully reproduces the header and detail formats
 * from {@code RPTPOS00.cbl}, {@code RPTAUD00.cbl}, and {@code RPTSTA00.cbl}:
 * <ul>
 *   <li>A line of 132 asterisks</li>
 *   <li>A centred title line</li>
 *   <li>A {@code REPORT DATE:} line</li>
 *   <li>Fixed-width detail lines matching the COBOL PIC clauses</li>
 * </ul>
 */
public final class LegacyTextFormatter {

    /** Width of every report line &mdash; matches COBOL {@code PIC X(132)}. */
    public static final int LINE_WIDTH = 132;

    private static final DecimalFormat QUANTITY_FMT = new DecimalFormat("###,###,##0.00");
    private static final DecimalFormat VALUE_FMT = new DecimalFormat("$###,###,##0.00");
    private static final DecimalFormat CHANGE_FMT = new DecimalFormat("+##0.00;-##0.00");
    private static final DecimalFormat COUNT_FMT = new DecimalFormat("###,###,##0");
    private static final DecimalFormat RESPONSE_FMT = new DecimalFormat("##,##0.000");
    private static final DecimalFormat RATE_FMT = new DecimalFormat("##0.00");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    public LegacyTextFormatter() {
    }

    public byte[] formatBytes(PositionReport report) {
        return format(report).getBytes(StandardCharsets.US_ASCII);
    }

    public byte[] formatBytes(AuditReport report) {
        return format(report).getBytes(StandardCharsets.US_ASCII);
    }

    public byte[] formatBytes(StatisticsReport report) {
        return format(report).getBytes(StandardCharsets.US_ASCII);
    }

    public String format(PositionReport report) {
        StringBuilder sb = new StringBuilder();
        appendHeaders(sb, "DAILY POSITION REPORT",
                DATE_FMT.format(report.reportDate()));
        for (PositionReport.PositionLine line : report.lines()) {
            sb.append(formatPositionLine(line)).append('\n');
        }
        sb.append(pad(separator(), LINE_WIDTH)).append('\n');
        String totals = "TOTAL POSITIONS: " + report.totals().positionCount()
                + "   TOTAL MARKET VALUE: "
                + VALUE_FMT.format(report.totals().totalMarketValue())
                + "   TOTAL COST BASIS: "
                + VALUE_FMT.format(report.totals().totalCostBasis());
        sb.append(pad(totals, LINE_WIDTH)).append('\n');
        return sb.toString();
    }

    public String format(AuditReport report) {
        StringBuilder sb = new StringBuilder();
        appendHeaders(sb, "SYSTEM AUDIT REPORT",
                DATE_FMT.format(report.reportDate()));
        sb.append(pad("AUDIT SUMMARY:", LINE_WIDTH)).append('\n');
        report.auditSummary().forEach((type, byAction) ->
                byAction.forEach((action, count) ->
                        sb.append(pad("  " + type + "/" + action + " = " + count,
                                        LINE_WIDTH))
                                .append('\n')));
        sb.append(pad(separator(), LINE_WIDTH)).append('\n');
        sb.append(pad("ERROR SUMMARY:", LINE_WIDTH)).append('\n');
        report.errorSummary().forEach((program, bySeverity) ->
                bySeverity.forEach((sev, count) ->
                        sb.append(pad("  " + program + " sev " + sev + " = "
                                        + count, LINE_WIDTH))
                                .append('\n')));
        sb.append(pad(separator(), LINE_WIDTH)).append('\n');
        AuditReport.ControlSummary c = report.control();
        sb.append(pad("CONTROL: audits=" + c.totalAuditRecords()
                + " errors=" + c.totalErrorRecords()
                + " success=" + c.successCount()
                + " failure=" + c.failureCount()
                + " warning=" + c.warningCount(), LINE_WIDTH)).append('\n');
        return sb.toString();
    }

    public String format(StatisticsReport report) {
        StringBuilder sb = new StringBuilder();
        appendHeaders(sb, "SYSTEM STATISTICS AND PERFORMANCE REPORT",
                DATE_FMT.format(report.reportDate()));
        sb.append(pad("DB2 CALLS:     " + COUNT_FMT.format(report.db2().calls())
                + "   AVG RESPONSE: " + RESPONSE_FMT.format(report.db2().avgResponse()),
                LINE_WIDTH)).append('\n');
        sb.append(pad("BATCH JOBS:    " + COUNT_FMT.format(report.batch().totalJobs())
                + "   SUCCESS RATE: " + RATE_FMT.format(report.batch().successRate()) + "%",
                LINE_WIDTH)).append('\n');
        sb.append(pad(separator(), LINE_WIDTH)).append('\n');
        sb.append(pad("TREND (7d) AVG RESPONSE: "
                + RESPONSE_FMT.format(report.trend().db2AvgResponseLast7d())
                + "   SUCCESS RATE: "
                + RATE_FMT.format(report.trend().batchSuccessRateLast7d()) + "%",
                LINE_WIDTH)).append('\n');
        return sb.toString();
    }

    private String formatPositionLine(PositionReport.PositionLine line) {
        String portfolio = pad(nullToEmpty(line.portfolioId()), 10);
        String description = pad(nullToEmpty(line.description()), 30);
        String quantity = leftPad(QUANTITY_FMT.format(
                line.quantity() == null ? BigDecimal.ZERO : line.quantity()), 15);
        String value = leftPad(VALUE_FMT.format(
                line.currentValue() == null ? BigDecimal.ZERO : line.currentValue()), 18);
        BigDecimal change = line.changePct() == null
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : line.changePct();
        String changeStr = leftPad(CHANGE_FMT.format(change), 8);
        String detail = portfolio + "  " + description + "  " + quantity
                + "  " + value + "  " + changeStr;
        return pad(detail, LINE_WIDTH);
    }

    private void appendHeaders(StringBuilder sb, String title, String date) {
        sb.append(repeat('*', LINE_WIDTH)).append('\n');
        sb.append(centre(title, LINE_WIDTH)).append('\n');
        sb.append(pad("REPORT DATE:   " + date, LINE_WIDTH)).append('\n');
    }

    private static String pad(String s, int width) {
        if (s == null) {
            s = "";
        }
        if (s.length() >= width) {
            return s.substring(0, width);
        }
        return s + repeat(' ', width - s.length());
    }

    private static String leftPad(String s, int width) {
        if (s == null) {
            s = "";
        }
        if (s.length() >= width) {
            return s.substring(s.length() - width);
        }
        return repeat(' ', width - s.length()) + s;
    }

    private static String centre(String s, int width) {
        if (s == null) {
            s = "";
        }
        if (s.length() >= width) {
            return s.substring(0, width);
        }
        int pad = (width - s.length()) / 2;
        return repeat(' ', pad) + s + repeat(' ', width - pad - s.length());
    }

    private static String repeat(char c, int count) {
        if (count <= 0) {
            return "";
        }
        char[] buf = new char[count];
        java.util.Arrays.fill(buf, c);
        return new String(buf);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String separator() {
        return repeat('-', 60);
    }
}
