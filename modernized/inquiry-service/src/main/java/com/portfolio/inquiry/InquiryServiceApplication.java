package com.portfolio.inquiry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class InquiryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InquiryServiceApplication.class, args);
    }
}
