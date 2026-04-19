package com.portfolio.reporting.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/** Reporting output configuration (directory + allowed formats). */
@Configuration
@ConfigurationProperties(prefix = "reporting.output")
public class DataSourceConfig {

    private String directory = "/var/reports/";
    private List<String> formats = List.of("CSV", "PDF");

    public String getDirectory() { return directory; }
    public void setDirectory(String directory) { this.directory = directory; }

    public List<String> getFormats() { return formats; }
    public void setFormats(List<String> formats) { this.formats = formats; }
}
