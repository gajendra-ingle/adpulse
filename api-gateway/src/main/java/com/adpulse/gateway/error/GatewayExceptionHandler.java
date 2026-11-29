package com.adpulse.gateway.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.util.concurrent.TimeoutException;


@Slf4j
@Order(-2)
@Component
@RequiredArgsConstructor
public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }
        HttpStatusCode status;
        String code;
        String message;

        if (ex instanceof ResponseStatusException rse) {
            status = rse.getStatusCode();
            code = status.value() == 503 ? "ADP-503-01" : "ADP-" + status.value();
            message = status.value() == 503
                    ? "Service is temporarily unavailable, please retry shortly"
                    : (rse.getReason() != null ? rse.getReason() : "Request could not be processed");
        } else if (ex instanceof ConnectException) {
            status = HttpStatus.SERVICE_UNAVAILABLE;
            code = "ADP-503-01";
            message = "Service is temporarily unavailable, please retry shortly";
        } else if (ex instanceof TimeoutException) {
            status = HttpStatus.GATEWAY_TIMEOUT;
            code = "ADP-504-01";
            message = "Upstream service timed out";
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
            code = "ADP-500-01";
            message = "An unexpected error occurred. Contact support and quote the correlationId.";
        }

        Object cid = exchange.getAttribute(GatewayErrorWriter.CORRELATION_ATTRIBUTE);
        if (status.is5xxServerError()) {
            log.error("Gateway error on {} {} [cid={}]: {}", exchange.getRequest().getMethod(),
                    exchange.getRequest().getPath().value(), cid, ex.toString(), ex);
        } else {
            log.warn("Gateway rejected {} {} [cid={}]: {}", exchange.getRequest().getMethod(),
                    exchange.getRequest().getPath().value(), cid, ex.getMessage());
        }
        return GatewayErrorWriter.write(exchange, objectMapper, status, code, message);
    }
}
