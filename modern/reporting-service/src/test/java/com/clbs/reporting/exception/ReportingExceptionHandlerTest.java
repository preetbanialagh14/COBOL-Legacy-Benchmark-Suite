package com.clbs.reporting.exception;

import com.clbs.reporting.model.ErrorCategory;
import com.clbs.reporting.model.ErrorSeverity;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class ReportingExceptionHandlerTest {

    private final ReportingExceptionHandler handler = new ReportingExceptionHandler();

    @Test
    void warningSeverityMapsTo200WithHeader() {
        ResponseEntity<ErrorResponse> response = handler.handle(new ReportingException(
                "RPTPOS00", ErrorCategory.PROCESSING, "PR04",
                ErrorSeverity.WARNING, "non-critical"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst("X-Reporting-Warning"))
                .isEqualTo("non-critical");
    }

    @Test
    void errorSeverityMapsTo422() {
        ResponseEntity<ErrorResponse> response = handler.handle(new ReportingException(
                "RPTAUD00", ErrorCategory.VALIDATION, "VL08",
                ErrorSeverity.ERROR, "bad input"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().severityCode()).isEqualTo(8);
    }

    @Test
    void severeSeverityMapsTo500() {
        ResponseEntity<ErrorResponse> response = handler.handle(new ReportingException(
                "RPTSTA00", ErrorCategory.VSAM, "VS12",
                ErrorSeverity.SEVERE, "file corruption"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Test
    void terminalSeverityMapsTo503() {
        ResponseEntity<ErrorResponse> response = handler.handle(new ReportingException(
                "RPTPOS00", ErrorCategory.SYSTEM, "SY16",
                ErrorSeverity.TERMINAL, "system down"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void illegalArgumentMapsTo422() {
        ResponseEntity<ErrorResponse> response = handler.handleBadArgument(
                new IllegalArgumentException("bad format"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().category()).isEqualTo(ErrorCategory.VALIDATION);
    }

    @Test
    void unexpectedExceptionMapsTo500() {
        ResponseEntity<ErrorResponse> response = handler.handleGeneric(
                new RuntimeException("boom"));
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().category()).isEqualTo(ErrorCategory.SYSTEM);
    }
}
