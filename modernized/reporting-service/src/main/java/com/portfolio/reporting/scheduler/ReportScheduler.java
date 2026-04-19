package com.portfolio.reporting.scheduler;

import com.portfolio.reporting.config.DataSourceConfig;
import com.portfolio.reporting.dto.AuditReport;
import com.portfolio.reporting.dto.PositionReport;
import com.portfolio.reporting.dto.StatisticsReport;
import com.portfolio.reporting.exception.ReturnCodes;
import com.portfolio.reporting.export.ReportExporter;
import com.portfolio.reporting.service.AuditReportService;
import com.portfolio.reporting.service.PositionReportService;
import com.portfolio.reporting.service.StatisticsReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Replaces RPTPOS.jcl / RPTAUD.jcl / RPTSTA.jcl.
 * Cron windows mirror the mainframe schedules (19:30/19:35/19:40 MON-FRI).
 */
@Component
@ConditionalOnProperty(value = "reporting.schedule.enabled", havingValue = "true", matchIfMissing = true)
public class ReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReportScheduler.class);

    private final PositionReportService positionService;
    private final AuditReportService auditService;
    private final StatisticsReportService statsService;
    private final ReportExporter exporter;
    private final DataSourceConfig outputConfig;

    @Value("${reporting.schedule.default-format:CSV}")
    private String defaultFormat;

    public ReportScheduler(PositionReportService positionService,
                           AuditReportService auditService,
                           StatisticsReportService statsService,
                           ReportExporter exporter,
                           DataSourceConfig outputConfig) {
        this.positionService = positionService;
        this.auditService = auditService;
        this.statsService = statsService;
        this.exporter = exporter;
        this.outputConfig = outputConfig;
    }

    @Scheduled(cron = "${reporting.schedule.position-report:0 30 19 * * MON-FRI}")
    public void runPositionReport() {
        run("RPTPOS00", "positions", () -> {
            LocalDate today = LocalDate.now();
            PositionReport report = positionService.generateDailyPositionReport(today);
            write("positions", today, exporter.positionReportToCsv(report).getBytes());
            return report.positions().size();
        });
    }

    @Scheduled(cron = "${reporting.schedule.audit-report:0 35 19 * * MON-FRI}")
    public void runAuditReport() {
        run("RPTAUD00", "audit", () -> {
            LocalDate today = LocalDate.now();
            AuditReport report = auditService.generateAuditReport(today);
            write("audit", today, exporter.auditReportToCsv(report).getBytes());
            return (int) report.auditTrailSummary().totalRecords();
        });
    }

    @Scheduled(cron = "${reporting.schedule.statistics-report:0 40 19 * * MON-FRI}")
    public void runStatisticsReport() {
        run("RPTSTA00", "statistics", () -> {
            LocalDate today = LocalDate.now();
            StatisticsReport report = statsService.generateStatisticsReport(today);
            write("statistics", today, exporter.statisticsReportToCsv(report).getBytes());
            return (int) report.db2().totalCalls();
        });
    }

    private void run(String program, String reportName, ThrowingSupplier<Integer> body) {
        String correlationId = UUID.randomUUID().toString();
        MDC.put("correlationId", correlationId);
        MDC.put("program", program);
        long start = System.currentTimeMillis();
        log.info("Starting {} scheduled report", program);
        try {
            int count = body.get();
            long elapsed = System.currentTimeMillis() - start;
            log.info("Completed {} rc={} records={} elapsedMs={}",
                    program, ReturnCodes.SUCCESS, count, elapsed);
        } catch (Exception e) {
            long elapsed = System.currentTimeMillis() - start;
            log.error("Failed {} rc={} elapsedMs={} error={}",
                    program, ReturnCodes.SEVERE, elapsed, e.getMessage(), e);
        } finally {
            MDC.remove("correlationId");
            MDC.remove("program");
        }
    }

    private void write(String name, LocalDate date, byte[] payload) throws IOException {
        Path dir = Paths.get(outputConfig.getDirectory());
        Files.createDirectories(dir);
        String ext = "CSV".equalsIgnoreCase(defaultFormat) ? "csv" : "pdf";
        Path out = dir.resolve(name + "-" + date + "." + ext);
        Files.write(out, payload);
        log.info("Wrote {} bytes to {}", payload.length, out);
    }

    @FunctionalInterface
    private interface ThrowingSupplier<T> {
        T get() throws Exception;
    }
}
