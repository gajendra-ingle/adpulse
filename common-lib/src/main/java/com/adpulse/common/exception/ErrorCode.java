package com.adpulse.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "ADP-400-01"),
    MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "ADP-400-02"),
    INVALID_TRACKING_TOKEN(HttpStatus.BAD_REQUEST, "ADP-400-03"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "ADP-401-01"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "ADP-401-02"),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "ADP-401-03"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "ADP-403-01"),
    ACCOUNT_DISABLED(HttpStatus.FORBIDDEN, "ADP-403-02"),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "ADP-404-01"),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "ADP-405-01"),
    UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "ADP-415-01"),
    DUPLICATE_RESOURCE(HttpStatus.CONFLICT, "ADP-409-01"),
    CONCURRENT_MODIFICATION(HttpStatus.CONFLICT, "ADP-409-02"),
    DATA_INTEGRITY_VIOLATION(HttpStatus.CONFLICT, "ADP-409-03"),
    BUSINESS_RULE_VIOLATION(HttpStatus.UNPROCESSABLE_ENTITY, "ADP-422-01"),
    INVALID_STATE_TRANSITION(HttpStatus.UNPROCESSABLE_ENTITY, "ADP-422-02"),
    DOWNSTREAM_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "ADP-503-01"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "ADP-500-01");

    private final HttpStatus status;
    private final String code;

    ErrorCode(HttpStatus status, String code) {
        this.status = status;
        this.code = code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }
}
