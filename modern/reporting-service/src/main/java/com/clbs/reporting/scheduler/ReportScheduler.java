package com.clbs.reporting.scheduler;

import com.clbs.reporting.service.AuditReportService;
import com.clbs.reporting.service.PositionReportService;
import com.clbs.reporting.service.StatisticsReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Modern replacement for the JCL triggers that launched the three reporting
 * batch programs at fixed wall-clock times. Cron expressions preserve the
 * original windows declared in {@code RPTPOS.jcl}, {@code RPTAUD.jcl}, and
 * {@code RPTSTA.jcl} (CLASS=A weekday schedule).
 */
@Component
public class ReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReportScheduler.class);

    private final PositionReportService positionReportService;
    private final AuditReportService auditReportService;
    private final StatisticsReportService statisticsReportService;

    public ReportScheduler(PositionReportService positionReportService,
                           AuditReportService auditReportService,
                           StatisticsReportService statisticsReportService) {
        this.positionReportService = positionReportService;
        this.auditReportService = auditReportService;
        this.statisticsReportService = statisticsReportService;
    }

    /** Daily position report at 18:00 on weekdays (replaces {@code RPTPOS.jcl}). */
    @Scheduled(cron = "${reporting.schedule.position:0 0 18 * * MON-FRI}")
    public void generateDailyPositionReport() {
        LocalDate date = LocalDate.now();
        log.info("Running scheduled Daily Position Report for {}", date);
        positionReportService.generate(date);
    }

    /** Audit report at 18:30 on weekdays (replaces {@code RPTAUD.jcl}). */
    @Scheduled(cron = "${reporting.schedule.audit:0 30 18 * * MON-FRI}")
    public void generateAuditReport() {
        LocalDate date = LocalDate.now();
        log.info("Running scheduled Audit Report for {}", date);
        auditReportService.generate(date, date);
    }

    /** Statistics report at 19:00 on weekdays (replaces {@code RPTSTA.jcl}). */
    @Scheduled(cron = "${reporting.schedule.statistics:0 0 19 * * MON-FRI}")
    public void generateStatisticsReport() {
        LocalDate date = LocalDate.now();
        log.info("Running scheduled Statistics Report for {}", date);
        statisticsReportService.generate(date);
    }
}
