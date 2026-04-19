package com.portfolio.reporting.export;

import com.opencsv.CSVWriter;
import com.portfolio.reporting.dto.AuditReport;
import com.portfolio.reporting.dto.PositionReport;
import com.portfolio.reporting.dto.PositionReport.PositionDetail;
import com.portfolio.reporting.dto.StatisticsReport;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.Objects;

/** Shared CSV/PDF export helpers for the three report DTOs. */
@Component
public class ReportExporter {

    public String positionReportToCsv(PositionReport report) {
        StringWriter sw = new StringWriter();
        try (CSVWriter csv = new CSVWriter(sw)) {
            csv.writeNext(new String[]{"portfolioId", "investmentId", "quantity",
                    "costBasis", "marketValue", "previousMarketValue", "changePercent",
                    "currency", "status"});
            for (PositionDetail d : report.positions()) {
                csv.writeNext(new String[]{
                        d.portfolioId(), d.investmentId(),
                        toStr(d.quantity()), toStr(d.costBasis()), toStr(d.marketValue()),
                        toStr(d.previousMarketValue()), toStr(d.changePercent()),
                        d.currency(), d.status()
                });
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write CSV", e);
        }
        return sw.toString();
    }

    public String auditReportToCsv(AuditReport report) {
        StringWriter sw = new StringWriter();
        try (CSVWriter csv = new CSVWriter(sw)) {
            csv.writeNext(new String[]{"section", "key", "value"});
            csv.writeNext(new String[]{"summary", "totalRecords",
                    String.valueOf(report.auditTrailSummary().totalRecords())});
            csv.writeNext(new String[]{"summary", "successCount",
                    String.valueOf(report.auditTrailSummary().successCount())});
            csv.writeNext(new String[]{"summary", "failureCount",
                    String.valueOf(report.auditTrailSummary().failureCount())});
            csv.writeNext(new String[]{"summary", "warningCount",
                    String.valueOf(report.auditTrailSummary().warningCount())});
            report.auditTrailSummary().byType().forEach((k, v) ->
                    csv.writeNext(new String[]{"byType", k, String.valueOf(v)}));
            report.auditTrailSummary().byAction().forEach((k, v) ->
                    csv.writeNext(new String[]{"byAction", k, String.valueOf(v)}));
            csv.writeNext(new String[]{"errors", "totalErrors",
                    String.valueOf(report.errorSummary().totalErrors())});
            report.errorSummary().byCategory().forEach((k, v) ->
                    csv.writeNext(new String[]{"errorCategory", k, String.valueOf(v)}));
            report.errorSummary().bySeverity().forEach((k, v) ->
                    csv.writeNext(new String[]{"errorSeverity", String.valueOf(k), String.valueOf(v)}));
            csv.writeNext(new String[]{"control", "reconciled",
                    String.valueOf(report.controlSummary().reconciled())});
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write CSV", e);
        }
        return sw.toString();
    }

    public String statisticsReportToCsv(StatisticsReport report) {
        StringWriter sw = new StringWriter();
        try (CSVWriter csv = new CSVWriter(sw)) {
            csv.writeNext(new String[]{"section", "key", "value"});
            csv.writeNext(new String[]{"db2", "totalCalls", String.valueOf(report.db2().totalCalls())});
            csv.writeNext(new String[]{"db2", "totalRowsRead", String.valueOf(report.db2().totalRowsRead())});
            csv.writeNext(new String[]{"db2", "totalRowsInserted", String.valueOf(report.db2().totalRowsInserted())});
            csv.writeNext(new String[]{"db2", "totalRowsUpdated", String.valueOf(report.db2().totalRowsUpdated())});
            csv.writeNext(new String[]{"db2", "totalRowsDeleted", String.valueOf(report.db2().totalRowsDeleted())});
            csv.writeNext(new String[]{"db2", "commits", String.valueOf(report.db2().totalCommits())});
            csv.writeNext(new String[]{"db2", "rollbacks", String.valueOf(report.db2().totalRollbacks())});
            csv.writeNext(new String[]{"db2", "averageResponseMillis", toStr(report.db2().averageResponseMillis())});
            csv.writeNext(new String[]{"batch", "totalJobs", String.valueOf(report.batch().totalJobs())});
            csv.writeNext(new String[]{"batch", "successfulJobs", String.valueOf(report.batch().successfulJobs())});
            csv.writeNext(new String[]{"batch", "failedJobs", String.valueOf(report.batch().failedJobs())});
            csv.writeNext(new String[]{"batch", "successRatePct", toStr(report.batch().successRatePct())});
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write CSV", e);
        }
        return sw.toString();
    }

    public byte[] toPdf(String title, String body) {
        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream stream = new PDPageContentStream(doc, page)) {
                stream.beginText();
                stream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                stream.newLineAtOffset(50, 750);
                stream.showText(title);
                stream.setFont(PDType1Font.COURIER, 9);
                stream.newLineAtOffset(0, -20);
                int y = 730;
                for (String line : body.split("\n")) {
                    if (y < 50) break;
                    stream.showText(line.length() > 120 ? line.substring(0, 120) : line);
                    stream.newLineAtOffset(0, -12);
                    y -= 12;
                }
                stream.endText();
            }
            doc.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to generate PDF", e);
        }
    }

    private String toStr(Object o) { return Objects.toString(o, ""); }
}
