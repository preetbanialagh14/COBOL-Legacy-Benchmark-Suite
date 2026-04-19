package com.portfolio.reporting.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/** Holds the three scheduler cron expressions that replace RPTPOS/RPTAUD/RPTSTA JCL jobs. */
@Configuration
@ConfigurationProperties(prefix = "reporting.schedule")
public class SchedulerConfig {

    private String positionReport = "0 30 19 * * MON-FRI";
    private String auditReport = "0 35 19 * * MON-FRI";
    private String statisticsReport = "0 40 19 * * MON-FRI";
    private boolean enabled = true;

    public String getPositionReport() { return positionReport; }
    public void setPositionReport(String positionReport) { this.positionReport = positionReport; }

    public String getAuditReport() { return auditReport; }
    public void setAuditReport(String auditReport) { this.auditReport = auditReport; }

    public String getStatisticsReport() { return statisticsReport; }
    public void setStatisticsReport(String statisticsReport) { this.statisticsReport = statisticsReport; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}
