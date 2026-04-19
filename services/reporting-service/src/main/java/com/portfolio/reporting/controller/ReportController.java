package com.portfolio.reporting.controller;

import com.portfolio.reporting.dto.AuditReportDTO;
import com.portfolio.reporting.dto.PositionReportDTO;
import com.portfolio.reporting.dto.StatisticsReportDTO;
import com.portfolio.reporting.formatter.CsvReportFormatter;
import com.portfolio.reporting.formatter.LegacyReportFormatter;
import com.portfolio.reporting.service.AuditReportService;
import com.portfolio.reporting.service.PositionReportService;
import com.portfolio.reporting.service.StatisticsReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Reports",
     description = "Replacement endpoints for the COBOL batch programs "
             + "RPTPOS00, RPTAUD00 and RPTSTA00.")
public class ReportController {

    private final PositionReportService positionReportService;
    private final AuditReportService auditReportService;
    private final StatisticsReportService statisticsReportService;
    private final LegacyReportFormatter legacyFormatter;
    private final CsvReportFormatter csvFormatter;

    public ReportController(PositionReportService positionReportService,
                            AuditReportService auditReportService,
                            StatisticsReportService statisticsReportService,
                            LegacyReportFormatter legacyFormatter,
                            CsvReportFormatter csvFormatter) {
        this.positionReportService = positionReportService;
        this.auditReportService = auditReportService;
        this.statisticsReportService = statisticsReportService;
        this.legacyFormatter = legacyFormatter;
        this.csvFormatter = csvFormatter;
    }

    @Operation(summary = "Daily portfolio position report (replaces RPTPOS00.cbl).")
    @GetMapping("/positions/daily")
    public ResponseEntity<?> dailyPositions(
            @Parameter(description = "Report date, defaults to today.")
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Wire format: json (default), legacy, or csv.")
            @RequestParam(name = "format", required = false) String format) {
        LocalDate target = date == null ? LocalDate.now() : date;
        PositionReportDTO dto =
                positionReportService.generateDailyPositionReport(target);
        return render(dto, ReportFormat.from(format),
                legacyFormatter::formatPositionReport,
                csvFormatter::formatPositionReport);
    }

    @Operation(summary = "System audit report (replaces RPTAUD00.cbl).")
    @GetMapping("/audit")
    public ResponseEntity<?> audit(
            @Parameter(description = "Start of the reporting window.")
            @RequestParam(name = "startDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End of the reporting window (inclusive).")
            @RequestParam(name = "endDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Wire format: json (default), legacy, or csv.")
            @RequestParam(name = "format", required = false) String format) {
        AuditReportDTO dto = auditReportService.generateAuditReport(startDate, endDate);
        return render(dto, ReportFormat.from(format),
                legacyFormatter::formatAuditReport,
                csvFormatter::formatAuditReport);
    }

    @Operation(summary = "System statistics report (replaces RPTSTA00.cbl).")
    @GetMapping("/statistics")
    public ResponseEntity<?> statistics(
            @Parameter(description = "Report date, defaults to today.")
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Wire format: json (default), legacy, or csv.")
            @RequestParam(name = "format", required = false) String format) {
        LocalDate target = date == null ? LocalDate.now() : date;
        StatisticsReportDTO dto =
                statisticsReportService.generateStatisticsReport(target);
        return render(dto, ReportFormat.from(format),
                legacyFormatter::formatStatisticsReport,
                csvFormatter::formatStatisticsReport);
    }

    private <T> ResponseEntity<?> render(T dto, ReportFormat format,
                                         java.util.function.Function<T, String> legacy,
                                         java.util.function.Function<T, String> csv) {
        return switch (format) {
            case JSON -> ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto);
            case LEGACY -> ResponseEntity.ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(legacy.apply(dto));
            case CSV -> ResponseEntity.ok()
                    .header("Content-Type", "text/csv")
                    .body(csv.apply(dto));
        };
    }
}
