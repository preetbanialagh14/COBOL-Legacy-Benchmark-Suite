package com.portfolio.reporting.formatter;

import com.portfolio.reporting.dto.AuditReportDTO;
import com.portfolio.reporting.dto.PositionDetailDTO;
import com.portfolio.reporting.dto.PositionReportDTO;
import com.portfolio.reporting.dto.StatisticsReportDTO;
import com.portfolio.reporting.dto.TransactionSummaryDTO;
import java.math.BigDecimal;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Renders report DTOs as CSV. Not part of the COBOL originals -- provided as
 * a convenience for downstream analytics.
 */
@Component
public class CsvReportFormatter {

    private static final String NL = "\n";

    public String formatPositionReport(PositionReportDTO r) {
        StringBuilder sb = new StringBuilder();
        sb.append("report_date,portfolio_id,investment_id,description,")
          .append("quantity,market_value,previous_value,cost_basis,")
          .append("change_percent,status").append(NL);
        for (PositionDetailDTO d : r.getPositionDetails()) {
            sb.append(csv(r.getReportDate())).append(',')
              .append(csv(d.getPortfolioId())).append(',')
              .append(csv(d.getInvestmentId())).append(',')
              .append(csv(d.getDescription())).append(',')
              .append(csv(d.getQuantity())).append(',')
              .append(csv(d.getMarketValue())).append(',')
              .append(csv(d.getPreviousValue())).append(',')
              .append(csv(d.getCostBasis())).append(',')
              .append(csv(d.getChangePercent())).append(',')
              .append(csv(d.getStatus())).append(NL);
        }
        sb.append(NL).append("transaction_type,count,total_amount").append(NL);
        for (TransactionSummaryDTO t : r.getTransactionSummary()) {
            sb.append(csv(t.getTransactionType())).append(',')
              .append(t.getCount()).append(',')
              .append(csv(t.getTotalAmount())).append(NL);
        }
        return sb.toString();
    }

    public String formatAuditReport(AuditReportDTO r) {
        StringBuilder sb = new StringBuilder();
        sb.append("section,key,count").append(NL);
        sb.append("audit_total,,").append(r.getAuditSummary().getTotalEntries()).append(NL);
        appendCounts(sb, "audit_by_type", r.getAuditSummary().getCountsByType());
        appendCounts(sb, "audit_by_action", r.getAuditSummary().getCountsByAction());
        appendCounts(sb, "audit_by_status", r.getAuditSummary().getCountsByStatus());
        sb.append("error_total,,").append(r.getErrorSummary().getTotalErrors()).append(NL);
        for (Map.Entry<Integer, Long> e :
                r.getErrorSummary().getCountsBySeverity().entrySet()) {
            sb.append("error_by_severity,").append(e.getKey()).append(',')
              .append(e.getValue()).append(NL);
        }
        appendCounts(sb, "error_by_program", r.getErrorSummary().getCountsByProgram());
        sb.append("control,total_processed,")
          .append(r.getTotalRecordsProcessed()).append(NL);
        sb.append("control,success_rate,")
          .append(csv(r.getSuccessRate())).append(NL);
        return sb.toString();
    }

    public String formatStatisticsReport(StatisticsReportDTO r) {
        StringBuilder sb = new StringBuilder();
        sb.append("metric,value").append(NL);
        sb.append("report_date,").append(csv(r.getReportDate())).append(NL);
        sb.append("db2_total_calls,").append(r.getDb2Metrics().getTotalCalls()).append(NL);
        sb.append("db2_avg_response_time,")
          .append(csv(r.getDb2Metrics().getAvgResponseTime())).append(NL);
        sb.append("db2_total_cpu_time,")
          .append(csv(r.getDb2Metrics().getTotalCpuTime())).append(NL);
        sb.append("db2_total_wait_time,")
          .append(csv(r.getDb2Metrics().getTotalWaitTime())).append(NL);
        sb.append("batch_total_jobs,").append(r.getBatchMetrics().getTotalJobs()).append(NL);
        sb.append("batch_success_count,")
          .append(r.getBatchMetrics().getSuccessCount()).append(NL);
        sb.append("batch_failed_count,")
          .append(r.getBatchMetrics().getFailedCount()).append(NL);
        sb.append("batch_success_rate,")
          .append(csv(r.getBatchMetrics().getSuccessRate())).append(NL);
        sb.append("batch_avg_elapsed_time,")
          .append(csv(r.getBatchMetrics().getAvgElapsedTime())).append(NL);
        return sb.toString();
    }

    private static void appendCounts(StringBuilder sb, String section,
                                     Map<?, Long> counts) {
        for (Map.Entry<?, Long> e : counts.entrySet()) {
            sb.append(section).append(',')
              .append(csv(String.valueOf(e.getKey()))).append(',')
              .append(e.getValue()).append(NL);
        }
    }

    private static String csv(Object value) {
        if (value == null) {
            return "";
        }
        String raw = value instanceof BigDecimal bd
                ? bd.toPlainString()
                : String.valueOf(value);
        if (raw.indexOf(',') >= 0 || raw.indexOf('"') >= 0 || raw.indexOf('\n') >= 0) {
            return '"' + raw.replace("\"", "\"\"") + '"';
        }
        return raw;
    }
}
