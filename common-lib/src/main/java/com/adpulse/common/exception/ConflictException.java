package com.adpulse.common.exception;

public class ConflictException extends AdPulseException {

    public ConflictException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}
