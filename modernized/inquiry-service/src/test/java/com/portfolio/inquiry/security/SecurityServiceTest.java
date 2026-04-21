package com.portfolio.inquiry.security;

import com.portfolio.inquiry.exception.AuthorizationException;
import com.portfolio.inquiry.model.AuditLogEntry;
import com.portfolio.inquiry.repository.AuditLogRepository;
import com.portfolio.inquiry.repository.AuthRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataAccessResourceFailureException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SecurityServiceTest {

    private AuthRepository authRepository;
    private AuditLogRepository auditRepository;
    private SecurityService service;

    @BeforeEach
    void setUp() {
        authRepository = mock(AuthRepository.class);
        auditRepository = mock(AuditLogRepository.class);
        service = new SecurityService(authRepository, auditRepository);
    }

    @Test
    void validateUserAcceptsMatchingUser() {
        service.validateUser("USER01", null);
        service.validateUser("USER01", "USER01");
    }

    @Test
    void validateUserRejectsMismatchWithResponseCode8() {
        assertThatThrownBy(() -> service.validateUser("USER01", "OTHER"))
            .isInstanceOfSatisfying(AuthorizationException.class, ex -> {
                assertThat(ex.getResponseCode()).isEqualTo(SecurityService.RC_ACCESS_DENIED);
                assertThat(ex.isAuthenticationFailure()).isTrue();
                assertThat(ex.getMessage()).isEqualTo("User validation failed");
            });
    }

    @Test
    void validateUserMissingCredentialsReturnsCode12() {
        assertThatThrownBy(() -> service.validateUser("", null))
            .isInstanceOfSatisfying(AuthorizationException.class, ex -> {
                assertThat(ex.getResponseCode()).isEqualTo(SecurityService.RC_SYSTEM_ERROR);
            });
    }

    @Test
    void authorizationGrantedWhenCountPositive() {
        when(authRepository
            .countByUserIdAndResourceAndAccessTypeAndGrantedTrue("USER01", "INQPORT", "READ"))
            .thenReturn(1L);
        service.checkAuth("USER01", "INQPORT", "READ");
    }

    @Test
    void authorizationDeniedThrowsAccessDenied() {
        when(authRepository
            .countByUserIdAndResourceAndAccessTypeAndGrantedTrue("USER01", "INQPORT", "READ"))
            .thenReturn(0L);

        assertThatThrownBy(() -> service.checkAuth("USER01", "INQPORT", "READ"))
            .isInstanceOfSatisfying(AuthorizationException.class, ex -> {
                assertThat(ex.getMessage()).isEqualTo("Access denied");
                assertThat(ex.getResponseCode()).isEqualTo(SecurityService.RC_ACCESS_DENIED);
                assertThat(ex.isAuthenticationFailure()).isFalse();
            });
    }

    @Test
    void authorizationSystemErrorMapsToCode12() {
        when(authRepository
            .countByUserIdAndResourceAndAccessTypeAndGrantedTrue(any(), any(), any()))
            .thenThrow(new DataAccessResourceFailureException("db down"));

        assertThatThrownBy(() -> service.checkAuth("USER01", "INQPORT", "READ"))
            .isInstanceOfSatisfying(AuthorizationException.class, ex ->
                assertThat(ex.getResponseCode()).isEqualTo(SecurityService.RC_SYSTEM_ERROR));
    }

    @Test
    void logAccessPersistsAuditRow() {
        service.logAccess("USER01", "T001", "INQP", "INQPORT", "READ", "S");

        ArgumentCaptor<AuditLogEntry> captor = ArgumentCaptor.forClass(AuditLogEntry.class);
        verify(auditRepository).save(captor.capture());
        AuditLogEntry saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo("USER01");
        assertThat(saved.getProgram()).isEqualTo("INQPORT");
        assertThat(saved.getOutcome()).isEqualTo("S");
    }

    @Test
    void logAccessSwallowsAuditFailure() {
        when(auditRepository.save(any()))
            .thenThrow(new DataAccessResourceFailureException("audit table offline"));
        // Must not throw; mirrors SECMGR.cbl P300 setting RC=12 silently.
        service.logAccess("USER01", "T001", "INQP", "INQPORT", "READ", "S");
    }
}
