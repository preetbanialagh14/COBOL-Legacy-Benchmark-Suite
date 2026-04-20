package com.portfolio.inquiry.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger metadata. Swagger UI is available at {@code /swagger-ui.html}.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI portfolioInquiryOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Portfolio Inquiry Service API")
                .description("Java/Spring Boot modernization of the COBOL online inquiry programs "
                        + "INQONLN, INQPORT, and INQHIST.")
                .version("1.0.0")
                .license(new License().name("Apache 2.0")));
    }
}
