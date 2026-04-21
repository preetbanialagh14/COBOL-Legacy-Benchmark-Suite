package com.clbs.reporting.controller;

import com.clbs.reporting.dto.AuditReport;
import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.dto.StatisticsReport;
import com.clbs.reporting.formatter.ReportFormat;
import com.clbs.reporting.service.AuditReportService;
import com.clbs.reporting.service.PositionReportService;
import com.clbs.reporting.service.ReportJobRegistry;
import com.clbs.reporting.service.ReportRenderService;
import com.clbs.reporting.service.StatisticsReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** REST surface for the reporting microservice. */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final PositionReportService positionReportService;
    private final AuditReportService auditReportService;
    private final StatisticsReportService statisticsReportService;
    private final ReportRenderService reportRenderService;
    private final ReportJobRegistry jobRegistry;

    public ReportController(PositionReportService positionReportService,
                            AuditReportService auditReportService,
                            StatisticsReportService statisticsReportService,
                            ReportRenderService reportRenderService,
                            ReportJobRegistry jobRegistry) {
        this.positionReportService = positionReportService;
        this.auditReportService = auditReportService;
        this.statisticsReportService = statisticsReportService;
        this.reportRenderService = reportRenderService;
        this.jobRegistry = jobRegistry;
    }

    /** Replaces {@code RPTPOS.jcl} &rarr; {@code RPTPOS00}. */
    @GetMapping("/positions")
    public ResponseEntity<byte[]> positions(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "json") String format) {
        LocalDate target = date == null ? LocalDate.now() : date;
        PositionReport report = positionReportService.generate(target);
        return reportRenderService.render(report, ReportFormat.fromString(format));
    }

    @GetMapping("/positions/{portfolioId}")
    public ResponseEntity<byte[]> positionsByPortfolio(
            @PathVariable String portfolioId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "json") String format) {
        LocalDate target = date == null ? LocalDate.now() : date;
        PositionReport report = positionReportService.generate(target);
        PositionReport filtered = new PositionReport(
                report.reportDate(),
                report.lines().stream()
                        .filter(line -> portfolioId.equals(line.portfolioId()))
                        .toList(),
                report.totals(),
                report.exceptions(),
                report.activity(),
                report.changePctTotal());
        return reportRenderService.render(filtered, ReportFormat.fromString(format));
    }

    /** Replaces {@code RPTAUD.jcl} &rarr; {@code RPTAUD00}. */
    @GetMapping("/audit")
    public ResponseEntity<byte[]> audit(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "json") String format) {
        AuditReport report = auditReportService.generate(fromDate, toDate);
        return reportRenderService.render(report, ReportFormat.fromString(format));
    }

    /** Replaces {@code RPTSTA.jcl} &rarr; {@code RPTSTA00}. */
    @GetMapping("/statistics")
    public ResponseEntity<byte[]> statistics(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "json") String format) {
        LocalDate target = date == null ? LocalDate.now() : date;
        StatisticsReport report = statisticsReportService.generate(target);
        return reportRenderService.render(report, ReportFormat.fromString(format));
    }

    /** Submits an async report job (mirrors JCL batch trigger). */
    @PostMapping("/generate")
    public ReportJobRegistry.Job generate(@RequestParam String kind) {
        ReportJobRegistry.Job job = jobRegistry.submit(kind);
        jobRegistry.complete(job.id());
        return jobRegistry.find(job.id()).orElseThrow();
    }

    @GetMapping("/status/{jobId}")
    public ReportJobRegistry.Job status(@PathVariable String jobId) {
        return jobRegistry.find(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown job: " + jobId));
    }
}
