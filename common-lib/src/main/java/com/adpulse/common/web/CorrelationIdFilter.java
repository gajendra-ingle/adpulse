package com.adpulse.common.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;


@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final Pattern SAFE_ID = Pattern.compile("^[A-Za-z0-9-]{8,64}$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String correlationId = request.getHeader(CorrelationConstants.HEADER);
        if (correlationId == null || !SAFE_ID.matcher(correlationId).matches()) {
            correlationId = UUID.randomUUID().toString();
        }
        MDC.put(CorrelationConstants.MDC_KEY, correlationId);
        response.setHeader(CorrelationConstants.HEADER, correlationId);

        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            logAccess(request, response, (System.nanoTime() - start) / 1_000_000);
            MDC.remove(CorrelationConstants.MDC_KEY);
        }
    }

    private void logAccess(HttpServletRequest request, HttpServletResponse response, long elapsedMs) {
        String uri = request.getRequestURI();
        if (uri.startsWith("/actuator")) {
            return;
        }
        int status = response.getStatus();
        String template = "HTTP {} {} -> {} in {} ms";
        if (status >= 500) {
            log.error(template, request.getMethod(), uri, status, elapsedMs);
        } else if (status >= 400) {
            log.warn(template, request.getMethod(), uri, status, elapsedMs);
        } else {
            log.info(template, request.getMethod(), uri, status, elapsedMs);
        }
    }
}
