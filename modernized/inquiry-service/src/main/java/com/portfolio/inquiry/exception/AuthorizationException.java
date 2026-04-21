package com.portfolio.inquiry.exception;

/**
 * Thrown from SecurityService when SECMGR.cbl would return response code 8
 * ("Access denied" / "User validation failed"). Maps to HTTP 401/403 based
 * on the originating SECMGR paragraph.
 */
public class AuthorizationException extends RuntimeException {

    /** Mirrors SECMGR.cbl SEC-RESPONSE-CODE values: 0=success, 8=denied, 12=system. */
    private final int responseCode;
    private final boolean authenticationFailure;

    public AuthorizationException(String message, int responseCode, boolean authenticationFailure) {
        super(message);
        this.responseCode = responseCode;
        this.authenticationFailure = authenticationFailure;
    }

    public int getResponseCode() {
        return responseCode;
    }

    public boolean isAuthenticationFailure() {
        return authenticationFailure;
    }
}
