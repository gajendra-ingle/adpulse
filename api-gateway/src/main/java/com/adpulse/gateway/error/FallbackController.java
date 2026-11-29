package com.adpulse.gateway.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
public class FallbackController {

    private final ObjectMapper objectMapper;

    @RequestMapping("/fallback/{service}")
    public Mono<Void> fallback(@PathVariable String service, ServerWebExchange exchange) {
        log.warn("Circuit breaker fallback triggered for {}", service);
        return GatewayErrorWriter.write(exchange, objectMapper, HttpStatus.SERVICE_UNAVAILABLE, "ADP-503-01",
                service + " is temporarily unavailable, please retry shortly");
    }
}
