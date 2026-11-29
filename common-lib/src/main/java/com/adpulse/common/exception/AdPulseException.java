package com.adpulse.common.exception;


public class AdPulseException extends RuntimeException {

    private final ErrorCode errorCode;

    public AdPulseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public AdPulseException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
