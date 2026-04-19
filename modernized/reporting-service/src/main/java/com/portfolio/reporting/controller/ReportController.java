package com.portfolio.reporting.controller;

import com.portfolio.reporting.dto.AuditReport;
import com.portfolio.reporting.dto.PositionReport;
import com.portfolio.reporting.dto.StatisticsReport;
import com.portfolio.reporting.export.ReportExporter;
import com.portfolio.reporting.service.AuditReportService;
import com.portfolio.reporting.service.PositionReportService;
import com.portfolio.reporting.service.StatisticsReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final PositionReportService positionService;
    private final AuditReportService auditService;
    private final StatisticsReportService statsService;
    private final ReportExporter exporter;

    public ReportController(PositionReportService positionService,
                            AuditReportService auditService,
                            StatisticsReportService statsService,
                            ReportExporter exporter) {
        this.positionService = positionService;
        this.auditService = auditService;
        this.statsService = statsService;
        this.exporter = exporter;
    }

    // ---------------------------------------------------------------- position

    @GetMapping("/positions")
    public PositionReport getPositionReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return positionService.generateDailyPositionReport(date);
    }

    @GetMapping("/positions/export")
    public ResponseEntity<byte[]> exportPositionReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "csv") String format) {
        PositionReport report = positionService.generateDailyPositionReport(date);
        return renderExport("positions", date, format,
                () -> exporter.positionReportToCsv(report),
                () -> exporter.toPdf("Daily Position Report " + date,
                        exporter.positionReportToCsv(report)));
    }

    @PostMapping("/positions/generate")
    public ResponseEntity<Map<String, Object>> generatePositions(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate target = date == null ? LocalDate.now() : date;
        CompletableFuture.runAsync(() -> positionService.generateDailyPositionReport(target));
        return accepted("positions", target);
    }

    // ---------------------------------------------------------------- audit

    @GetMapping("/audit")
    public AuditReport getAuditReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return auditService.generateAuditReport(date);
    }

    @GetMapping("/audit/export")
    public ResponseEntity<byte[]> exportAuditReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "csv") String format) {
        AuditReport report = auditService.generateAuditReport(date);
        return renderExport("audit", date, format,
                () -> exporter.auditReportToCsv(report),
                () -> exporter.toPdf("System Audit Report " + date,
                        exporter.auditReportToCsv(report)));
    }

    @PostMapping("/audit/generate")
    public ResponseEntity<Map<String, Object>> generateAudit(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate target = date == null ? LocalDate.now() : date;
        CompletableFuture.runAsync(() -> auditService.generateAuditReport(target));
        return accepted("audit", target);
    }

    // ---------------------------------------------------------------- statistics

    @GetMapping("/statistics")
    public StatisticsReport getStatisticsReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return statsService.generateStatisticsReport(date);
    }

    @GetMapping("/statistics/export")
    public ResponseEntity<byte[]> exportStatisticsReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "csv") String format) {
        StatisticsReport report = statsService.generateStatisticsReport(date);
        return renderExport("statistics", date, format,
                () -> exporter.statisticsReportToCsv(report),
                () -> exporter.toPdf("System Statistics Report " + date,
                        exporter.statisticsReportToCsv(report)));
    }

    @PostMapping("/statistics/generate")
    public ResponseEntity<Map<String, Object>> generateStatistics(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate target = date == null ? LocalDate.now() : date;
        CompletableFuture.runAsync(() -> statsService.generateStatisticsReport(target));
        return accepted("statistics", target);
    }

    // ---------------------------------------------------------------- health

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("status", "UP");
        out.put("service", "reporting-service");
        out.put("cobolMapping", Map.of(
                "positions", "RPTPOS00",
                "audit", "RPTAUD00",
                "statistics", "RPTSTA00"));
        return out;
    }

    // ---------------------------------------------------------------- helpers

    private ResponseEntity<byte[]> renderExport(String name,
                                                 LocalDate date,
                                                 String format,
                                                 java.util.function.Supplier<String> csv,
                                                 java.util.function.Supplier<byte[]> pdf) {
        String fmt = format == null ? "csv" : format.toLowerCase(Locale.ROOT);
        HttpHeaders headers = new HttpHeaders();
        if ("pdf".equals(fmt)) {
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.set(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + name + "-" + date + ".pdf\"");
            return new ResponseEntity<>(pdf.get(), headers, 200);
        }
        if (!"csv".equals(fmt)) {
            throw new IllegalArgumentException("Unsupported format: " + format);
        }
        headers.setContentType(MediaType.valueOf("text/csv"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + name + "-" + date + ".csv\"");
        return new ResponseEntity<>(csv.get().getBytes(), headers, 200);
    }

    private ResponseEntity<Map<String, Object>> accepted(String report, LocalDate date) {
        log.info("Async generation requested for {} on {}", report, date);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "ACCEPTED");
        body.put("report", report);
        body.put("date", date.toString());
        return ResponseEntity.accepted().body(body);
    }
}
