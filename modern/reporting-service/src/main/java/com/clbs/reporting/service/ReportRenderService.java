package com.clbs.reporting.service;

import com.clbs.reporting.dto.AuditReport;
import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.dto.StatisticsReport;
import com.clbs.reporting.formatter.CsvReportFormatter;
import com.clbs.reporting.formatter.LegacyTextFormatter;
import com.clbs.reporting.formatter.PdfReportFormatter;
import com.clbs.reporting.formatter.ReportFormat;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * Central dispatcher that renders a structured report DTO in the requested
 * {@link ReportFormat} and wraps the result in a {@link ResponseEntity}
 * with appropriate content type and filename.
 */
@Service
public class ReportRenderService {

    private final ObjectMapper objectMapper;
    private final LegacyTextFormatter legacyTextFormatter = new LegacyTextFormatter();
    private final CsvReportFormatter csvReportFormatter = new CsvReportFormatter();
    private final PdfReportFormatter pdfReportFormatter = new PdfReportFormatter();

    public ReportRenderService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ResponseEntity<byte[]> render(PositionReport report, ReportFormat format) {
        return toResponse(
                format,
                "position-" + report.reportDate(),
                switch (format) {
                    case JSON -> writeJson(report);
                    case CSV -> csvReportFormatter.format(report);
                    case PDF -> pdfReportFormatter.format(report);
                    case LEGACY_TEXT -> legacyTextFormatter.formatBytes(report);
                });
    }

    public ResponseEntity<byte[]> render(AuditReport report, ReportFormat format) {
        return toResponse(
                format,
                "audit-" + report.reportDate(),
                switch (format) {
                    case JSON -> writeJson(report);
                    case CSV -> csvReportFormatter.format(report);
                    case PDF -> pdfReportFormatter.format(report);
                    case LEGACY_TEXT -> legacyTextFormatter.formatBytes(report);
                });
    }

    public ResponseEntity<byte[]> render(StatisticsReport report, ReportFormat format) {
        return toResponse(
                format,
                "statistics-" + report.reportDate(),
                switch (format) {
                    case JSON -> writeJson(report);
                    case CSV -> csvReportFormatter.format(report);
                    case PDF -> pdfReportFormatter.format(report);
                    case LEGACY_TEXT -> legacyTextFormatter.formatBytes(report);
                });
    }

    private byte[] writeJson(Object value) {
        try {
            return objectMapper.writeValueAsBytes(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialise report to JSON", e);
        }
    }

    private ResponseEntity<byte[]> toResponse(ReportFormat format, String name, byte[] body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(format.contentType()));
        headers.setContentLength(body.length);
        headers.set(HttpHeaders.CONTENT_DISPOSITION,
                "inline; filename=\"" + name + "." + fileSuffix(format) + "\"");
        if (format == ReportFormat.LEGACY_TEXT) {
            headers.setContentType(new MediaType("text", "plain", StandardCharsets.US_ASCII));
        }
        return ResponseEntity.ok().headers(headers).body(body);
    }

    private static String fileSuffix(ReportFormat format) {
        return switch (format) {
            case JSON -> "json";
            case CSV -> "csv";
            case PDF -> "pdf";
            case LEGACY_TEXT -> "txt";
        };
    }
}
