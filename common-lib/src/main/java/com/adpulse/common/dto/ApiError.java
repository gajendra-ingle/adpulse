package com.adpulse.common.dto;

import com.adpulse.common.exception.ErrorCode;
import com.adpulse.common.web.CorrelationConstants;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        String correlationId,
        List<FieldViolation> violations) {

    public static ApiError of(ErrorCode errorCode, String message, String path, List<FieldViolation> violations) {
        return new ApiError(
                Instant.now(),
                errorCode.getStatus().value(),
                errorCode.getStatus().getReasonPhrase(),
                errorCode.getCode(),
                message,
                path,
                MDC.get(CorrelationConstants.MDC_KEY),
                violations == null ? List.of() : violations);
    }
}
