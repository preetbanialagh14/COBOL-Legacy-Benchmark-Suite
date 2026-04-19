package com.portfolio.reporting.formatter;

import com.portfolio.reporting.dto.AuditReportDTO;
import com.portfolio.reporting.dto.PositionDetailDTO;
import com.portfolio.reporting.dto.PositionReportDTO;
import com.portfolio.reporting.dto.StatisticsReportDTO;
import com.portfolio.reporting.dto.TransactionSummaryDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Produces the 132-character fixed-width reports emitted by the COBOL
 * programs RPTPOS00, RPTAUD00 and RPTSTA00.
 *
 * <p>The layout strictly follows the PIC clauses in the COBOL sources:
 * every line is right-padded with spaces to exactly 132 columns.</p>
 */
@Component
public class LegacyReportFormatter {

    public static final int LINE_WIDTH = 132;
    public static final String LINE_SEPARATOR = "\n";

    private static final DateTimeFormatter COBOL_DATE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public String formatPositionReport(PositionReportDTO report) {
        StringBuilder sb = new StringBuilder();
        writeHeaders(sb, "DAILY POSITION REPORT", report.getReportDate(), 40, 52);
        for (PositionDetailDTO d : report.getPositionDetails()) {
            sb.append(padLine(formatPositionDetail(d))).append(LINE_SEPARATOR);
        }
        sb.append(padLine(formatPositionTotals(report))).append(LINE_SEPARATOR);
        for (TransactionSummaryDTO s : report.getTransactionSummary()) {
            String line = String.format("  TRN %-2s COUNT: %,11d  TOTAL: %s",
                    s.getTransactionType(),
                    s.getCount(),
                    formatCurrency(s.getTotalAmount(), 13));
            sb.append(padLine(line)).append(LINE_SEPARATOR);
        }
        sb.append(padLine(formatPositionMetrics(report))).append(LINE_SEPARATOR);
        return sb.toString();
    }

    public String formatAuditReport(AuditReportDTO report) {
        StringBuilder sb = new StringBuilder();
        writeHeaders(sb, "SYSTEM AUDIT REPORT", report.getStartDate(), 40, 52);

        sb.append(padLine("AUDIT SUMMARY")).append(LINE_SEPARATOR);
        sb.append(padLine(String.format(
                "  TOTAL ENTRIES: %,11d", report.getAuditSummary().getTotalEntries())))
                .append(LINE_SEPARATOR);
        writeMap(sb, "  BY TYPE:   ", report.getAuditSummary().getCountsByType());
        writeMap(sb, "  BY ACTION: ", report.getAuditSummary().getCountsByAction());
        writeMap(sb, "  BY STATUS: ", report.getAuditSummary().getCountsByStatus());

        sb.append(padLine("ERROR SUMMARY")).append(LINE_SEPARATOR);
        sb.append(padLine(String.format(
                "  TOTAL ERRORS:  %,11d", report.getErrorSummary().getTotalErrors())))
                .append(LINE_SEPARATOR);
        for (Map.Entry<Integer, Long> e :
                report.getErrorSummary().getCountsBySeverity().entrySet()) {
            sb.append(padLine(String.format(
                    "  SEVERITY %d COUNT: %,11d", e.getKey(), e.getValue())))
                    .append(LINE_SEPARATOR);
        }
        writeMap(sb, "  BY PROGRAM: ", report.getErrorSummary().getCountsByProgram());

        sb.append(padLine("CONTROL SUMMARY")).append(LINE_SEPARATOR);
        sb.append(padLine(String.format(
                "  TOTAL PROCESSED: %,11d  SUCCESS RATE: %s%%",
                report.getTotalRecordsProcessed(),
                formatPct(report.getSuccessRate()))))
                .append(LINE_SEPARATOR);
        return sb.toString();
    }

    public String formatStatisticsReport(StatisticsReportDTO report) {
        StringBuilder sb = new StringBuilder();
        writeHeaders(sb, "SYSTEM STATISTICS AND PERFORMANCE REPORT",
                report.getReportDate(), 35, 62);

        // DB2 DETAIL -- mirrors RPTSTA00 lines 78-84.
        String db2Line = String.format(
                "%-20s%s%-20s%-20s%s",
                "DB2 CALLS:",
                formatCount11(report.getDb2Metrics().getTotalCalls()),
                "",
                "AVG RESPONSE:",
                formatResponse(report.getDb2Metrics().getAvgResponseTime()));
        sb.append(padLine(db2Line)).append(LINE_SEPARATOR);

        // BATCH DETAIL -- mirrors RPTSTA00 lines 86-93.
        String batchLine = String.format(
                "%-20s%s%-10s%-20s%s%%",
                "BATCH JOBS:",
                formatCount9(report.getBatchMetrics().getTotalJobs()),
                "",
                "SUCCESS RATE:",
                formatPct(report.getBatchMetrics().getSuccessRate()));
        sb.append(padLine(batchLine)).append(LINE_SEPARATOR);

        sb.append(padLine(String.format(
                "  SUCCESS COUNT: %,11d    FAILED COUNT: %,11d",
                report.getBatchMetrics().getSuccessCount(),
                report.getBatchMetrics().getFailedCount())))
                .append(LINE_SEPARATOR);
        return sb.toString();
    }

    // ----- helpers -----

    private void writeHeaders(StringBuilder sb, String title, LocalDate reportDate,
                              int leftPad, int titleWidth) {
        sb.append(repeat('*', LINE_WIDTH)).append(LINE_SEPARATOR);
        String centered = repeat(' ', leftPad)
                + padRight(title, titleWidth)
                + repeat(' ', leftPad);
        sb.append(padLine(centered)).append(LINE_SEPARATOR);
        String date = reportDate == null ? "" : reportDate.format(COBOL_DATE);
        sb.append(padLine(padRight("REPORT DATE:", 15) + date))
                .append(LINE_SEPARATOR);
    }

    private void writeMap(StringBuilder sb, String prefix, Map<?, Long> counts) {
        for (Map.Entry<?, Long> e : counts.entrySet()) {
            sb.append(padLine(String.format("%s%-15s %,11d",
                    prefix, String.valueOf(e.getKey()), e.getValue())))
                    .append(LINE_SEPARATOR);
        }
    }

    String formatPositionDetail(PositionDetailDTO d) {
        return padRight(nullToEmpty(d.getPortfolioId()), 10)
                + "  "
                + padRight(nullToEmpty(d.getDescription()), 30)
                + "  "
                + formatQuantity(d.getQuantity())
                + "  "
                + formatCurrency(d.getMarketValue(), 15)
                + "  "
                + formatSignedPct(d.getChangePercent());
    }

    private String formatPositionTotals(PositionReportDTO r) {
        return String.format("TOTALS: MKT=%s  COST=%s  G/L=%s",
                formatCurrency(r.getTotalMarketValue(), 15),
                formatCurrency(r.getTotalCostBasis(), 15),
                formatCurrency(r.getTotalGainLoss(), 15));
    }

    private String formatPositionMetrics(PositionReportDTO r) {
        return String.format(
                "METRICS: POSITIONS=%,7d  ACTIVE=%,7d  CLOSED=%,7d  EXCEPTIONS=%,7d",
                r.getTotalPositions(), r.getActiveCount(), r.getClosedCount(),
                r.getExceptions().size());
    }

    // ---------- numeric PIC emulation ----------

    /** PIC ZZZ,ZZZ,ZZ9.99 -- 14 characters, zero-suppressed. */
    static String formatQuantity(BigDecimal q) {
        BigDecimal v = q == null ? BigDecimal.ZERO : q;
        String s = String.format("%,.2f", v.setScale(2, RoundingMode.HALF_UP));
        // Zero-suppress leading '0' before comma/digits to match ZZZ pattern.
        return padLeft(s, 14);
    }

    /** PIC $$$$,$$$,$$9.99 -- floating '$' + right-justified. */
    static String formatCurrency(BigDecimal v, int width) {
        BigDecimal value = v == null ? BigDecimal.ZERO : v;
        String body = String.format("$%,.2f", value.abs().setScale(2, RoundingMode.HALF_UP));
        if (value.signum() < 0) {
            body = "-" + body;
        }
        return padLeft(body, width);
    }

    /** PIC +ZZ9.99 -- signed, zero-suppressed. */
    static String formatSignedPct(BigDecimal pct) {
        BigDecimal v = pct == null ? BigDecimal.ZERO : pct;
        v = v.setScale(2, RoundingMode.HALF_UP);
        String sign = v.signum() < 0 ? "-" : "+";
        return padLeft(sign + v.abs().toPlainString(), 7);
    }

    /** PIC ZZ,ZZ9.999 -- right-justified, 10 cols. */
    static String formatResponse(BigDecimal v) {
        BigDecimal value = v == null ? BigDecimal.ZERO : v;
        String body = String.format("%,.3f", value.setScale(3, RoundingMode.HALF_UP));
        return padLeft(body, 10);
    }

    /** PIC ZZZ,ZZZ,ZZ9 -- right-justified integer, 11 cols. */
    static String formatCount11(long v) {
        return padLeft(String.format("%,d", v), 11);
    }

    /** PIC ZZZ,ZZ9 -- right-justified integer, 7 cols. */
    static String formatCount9(long v) {
        return padLeft(String.format("%,d", v), 7);
    }

    /** PIC ZZ9.99 -- 6 cols. */
    static String formatPct(BigDecimal v) {
        BigDecimal value = v == null ? BigDecimal.ZERO : v;
        return padLeft(value.setScale(2, RoundingMode.HALF_UP).toPlainString(), 6);
    }

    static String padRight(String s, int width) {
        String v = nullToEmpty(s);
        if (v.length() >= width) {
            return v.substring(0, width);
        }
        return v + repeat(' ', width - v.length());
    }

    static String padLeft(String s, int width) {
        String v = nullToEmpty(s);
        if (v.length() >= width) {
            return v.substring(v.length() - width);
        }
        return repeat(' ', width - v.length()) + v;
    }

    static String padLine(String s) {
        String v = nullToEmpty(s);
        if (v.length() >= LINE_WIDTH) {
            return v.substring(0, LINE_WIDTH);
        }
        return v + repeat(' ', LINE_WIDTH - v.length());
    }

    private static String repeat(char c, int n) {
        if (n <= 0) {
            return "";
        }
        char[] buf = new char[n];
        for (int i = 0; i < n; i++) {
            buf[i] = c;
        }
        return new String(buf);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
