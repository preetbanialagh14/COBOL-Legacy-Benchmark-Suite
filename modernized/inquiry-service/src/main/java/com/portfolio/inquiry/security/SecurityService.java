package com.portfolio.inquiry.security;

import com.portfolio.inquiry.exception.AuthorizationException;
import com.portfolio.inquiry.model.AuditLogEntry;
import com.portfolio.inquiry.repository.AuditLogRepository;
import com.portfolio.inquiry.repository.AuthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Replaces src/programs/online/SECMGR.cbl.
 *
 * The COBOL program routes requests through an EVALUATE block on
 * SEC-REQUEST-TYPE (lines 42-52). The same three-step flow is preserved:
 *
 * <ol>
 *   <li>{@link #validateUser(String, String)} &mdash; SECMGR.cbl
 *       P100-VALIDATE-USER (lines 56-76). JWT validation happens in
 *       {@link JwtAuthFilter}; this method cross-checks the authenticated
 *       principal against the user-id supplied by the caller.</li>
 *   <li>{@link #checkAuth(String, String, String)} &mdash; SECMGR.cbl
 *       P200-CHECK-AUTH (lines 78-101). Queries the AUTHFILE table.</li>
 *   <li>{@link #logAccess(String, String, String, String, String, String)}
 *       &mdash; SECMGR.cbl P300-LOG-ACCESS (lines 105-133). Asynchronously
 *       inserts an AUDITLOG row.</li>
 * </ol>
 *
 * Response codes follow the COBOL convention:
 * <ul>
 *   <li>0 &mdash; success</li>
 *   <li>8 &mdash; access denied / user validation failed</li>
 *   <li>12 &mdash; system error (credentials unavailable, audit insert failed)</li>
 * </ul>
 */
@Service
public class SecurityService {

    public static final int RC_SUCCESS = 0;
    public static final int RC_ACCESS_DENIED = 8;
    public static final int RC_SYSTEM_ERROR = 12;

    private static final Logger log = LoggerFactory.getLogger(SecurityService.class);

    private final AuthRepository authRepository;
    private final AuditLogRepository auditLogRepository;

    public SecurityService(AuthRepository authRepository, AuditLogRepository auditLogRepository) {
        this.authRepository = authRepository;
        this.auditLogRepository = auditLogRepository;
    }

    /** SECMGR.cbl P100-VALIDATE-USER (lines 56-76). */
    public void validateUser(String authenticatedUser, String requestUserId) {
        if (authenticatedUser == null || authenticatedUser.isBlank()) {
            // Matches P100 ELSE-branch: "Unable to obtain user credentials" &rarr; RC=12.
            throw new AuthorizationException(
                "Unable to obtain user credentials", RC_SYSTEM_ERROR, true);
        }
        if (requestUserId != null && !requestUserId.isBlank()
            && !authenticatedUser.equals(requestUserId)) {
            // Matches P100 "User validation failed" &rarr; RC=8.
            throw new AuthorizationException(
                "User validation failed", RC_ACCESS_DENIED, true);
        }
    }

    /** SECMGR.cbl P200-CHECK-AUTH (lines 78-101). */
    public void checkAuth(String userId, String resource, String accessType) {
        long count;
        try {
            count = authRepository
                .countByUserIdAndResourceAndAccessTypeAndGrantedTrue(userId, resource, accessType);
        } catch (RuntimeException ex) {
            // Matches P200 WHEN OTHER "Authorization check failed" &rarr; RC=12.
            log.warn("SECMGR P200-CHECK-AUTH failed for user={} resource={}: {}",
                userId, resource, ex.getMessage());
            throw new AuthorizationException(
                "Authorization check failed", RC_SYSTEM_ERROR, false);
        }
        if (count == 0) {
            // Matches P200 "Access denied" &rarr; RC=8.
            throw new AuthorizationException("Access denied", RC_ACCESS_DENIED, false);
        }
    }

    /** SECMGR.cbl P300-LOG-ACCESS (lines 105-133). Async so audit I/O does not
     *  block the request thread. */
    @Async
    public void logAccess(String userId, String terminalId, String transId,
                          String program, String accessType, String outcome) {
        try {
            AuditLogEntry entry = new AuditLogEntry();
            entry.setEventTime(LocalDateTime.now());
            entry.setUserId(userId);
            entry.setTerminalId(terminalId);
            entry.setTransId(transId);
            entry.setProgram(program);
            entry.setAccessType(accessType);
            entry.setOutcome(outcome == null ? "S" : outcome);
            auditLogRepository.save(entry);
        } catch (RuntimeException ex) {
            // P300 "Audit logging failed" &rarr; RC=12. Do not fail the request;
            // the COBOL version returns RC=12 but the CICS LINK is fire-and-forget
            // when driven from INQONLN's post-call branch.
            log.error("SECMGR P300-LOG-ACCESS failed for user={} program={}: {}",
                userId, program, ex.getMessage());
        }
    }
}
