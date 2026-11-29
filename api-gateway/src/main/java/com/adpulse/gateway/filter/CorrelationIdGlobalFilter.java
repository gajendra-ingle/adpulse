package com.adpulse.gateway.filter;

import com.adpulse.gateway.error.GatewayErrorWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;
import java.util.regex.Pattern;


@Slf4j
@Component
public class CorrelationIdGlobalFilter implements GlobalFilter, Ordered {

    public static final String HEADER = "X-Correlation-Id";
    private static final Pattern SAFE_ID = Pattern.compile("^[A-Za-z0-9-]{8,64}$");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String incoming = exchange.getRequest().getHeaders().getFirst(HEADER);
        String correlationId = incoming != null && SAFE_ID.matcher(incoming).matches()
                ? incoming
                : UUID.randomUUID().toString();

        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(h -> h.set(HEADER, correlationId))
                .build();
        ServerWebExchange mutated = exchange.mutate().request(request).build();
        mutated.getAttributes().put(GatewayErrorWriter.CORRELATION_ATTRIBUTE, correlationId);
        mutated.getResponse().beforeCommit(() -> {
            mutated.getResponse().getHeaders().set(HEADER, correlationId);
            return Mono.empty();
        });

        long start = System.nanoTime();
        String method = request.getMethod().name();
        String path = request.getPath().value();

        return chain.filter(mutated).doFinally(signal -> {
            long elapsedMs = (System.nanoTime() - start) / 1_000_000;
            HttpStatusCode status = mutated.getResponse().getStatusCode();
            int code = status == null ? 0 : status.value();
            if (path.startsWith("/actuator")) {
                return;
            }
            if (code >= 500) {
                log.error("Gateway {} {} -> {} in {} ms [cid={}]", method, path, code, elapsedMs, correlationId);
            } else if (code >= 400) {
                log.warn("Gateway {} {} -> {} in {} ms [cid={}]", method, path, code, elapsedMs, correlationId);
            } else {
                log.info("Gateway {} {} -> {} in {} ms [cid={}]", method, path, code, elapsedMs, correlationId);
            }
        });
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
