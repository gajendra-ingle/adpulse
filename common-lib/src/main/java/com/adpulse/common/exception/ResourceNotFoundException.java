package com.adpulse.common.exception;

public class ResourceNotFoundException extends AdPulseException {

    public ResourceNotFoundException(String resource, Object id) {
        super(ErrorCode.RESOURCE_NOT_FOUND, String.format("%s with id '%s' was not found", resource, id));
    }
}
