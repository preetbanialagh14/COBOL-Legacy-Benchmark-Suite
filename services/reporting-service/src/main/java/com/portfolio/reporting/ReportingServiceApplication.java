package com.portfolio.reporting;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(
        title = "Portfolio Reporting Service",
        version = "1.0.0",
        description = "Java microservice replacing the COBOL report generators "
                + "RPTPOS00 (daily positions), RPTAUD00 (audit/errors) and "
                + "RPTSTA00 (system statistics)."))
public class ReportingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReportingServiceApplication.class, args);
    }
}
