package com.adpulse.common.web;

public final class CorrelationConstants {

    public static final String HEADER = "X-Correlation-Id";

    public static final String MDC_KEY = "correlationId";
    public static final String USER_MDC_KEY = "userId";
    public static final String EVENT_MDC_KEY = "eventId";

    private CorrelationConstants() {
    }
}
