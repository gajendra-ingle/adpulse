package com.adpulse.gateway.filter;

import com.adpulse.gateway.config.AdPulseGatewayProperties;
import com.adpulse.gateway.error.GatewayErrorWriter;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Rejects requests without a valid JWT at the edge, before they use downstream capacity.
 * Downstream services validate the token again.
 * Client-supplied identity headers are always removed so they cannot be spoofed.
 */
@Slf4j
@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";
    public static final String USER_ROLE_HEADER = "X-User-Role";
    private static final String INTERNAL_KEY_HEADER = "X-Internal-Api-Key";
    private static final String BEARER = "Bearer ";

    private final JwtParser jwtParser;
    private final List<PathPattern> publicPatterns;
    private final ObjectMapper objectMapper;

    public JwtAuthGlobalFilter(AdPulseGatewayProperties properties, ObjectMapper objectMapper) {
        byte[] secret = properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException("JWT_SECRET must be at least 32 bytes (256 bits) long");
        }
        this.jwtParser = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(secret))
                .requireIssuer(properties.jwt().issuer())
                .build();
        this.publicPatterns = properties.publicPaths().stream()
                .map(PathPatternParser.defaultInstance::parse)
                .toList();
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest sanitized = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove(USER_ID_HEADER);
                    h.remove(USER_ROLE_HEADER);
                    h.remove(INTERNAL_KEY_HEADER);
                })
                .build();

        PathContainer path = sanitized.getPath().pathWithinApplication();
        if (HttpMethod.OPTIONS.equals(sanitized.getMethod()) || isPublic(path)) {
            return chain.filter(exchange.mutate().request(sanitized).build());
        }

        String header = sanitized.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            return reject(exchange, "ADP-401-01", "Authentication is required to access this resource");
        }

        try {
            Claims claims = jwtParser.parseSignedClaims(header.substring(BEARER.length()).trim()).getPayload();
            if (!"access".equals(claims.get("typ", String.class))) {
                return reject(exchange, "ADP-401-02", "Token is not an access token");
            }
            ServerHttpRequest authenticated = sanitized.mutate()
                    .header(USER_ID_HEADER, claims.getSubject())
                    .header(USER_ROLE_HEADER, String.valueOf(claims.get("role", String.class)))
                    .build();
            return chain.filter(exchange.mutate().request(authenticated).build());
        } catch (ExpiredJwtException ex) {
            return reject(exchange, "ADP-401-02", "Access token has expired");
        } catch (JwtException | IllegalArgumentException ex) {
            return reject(exchange, "ADP-401-02", "Access token is invalid");
        }
    }

    private boolean isPublic(PathContainer path) {
        return publicPatterns.stream().anyMatch(p -> p.matches(path));
    }

    private Mono<Void> reject(ServerWebExchange exchange, String code, String message) {
        log.warn("Gateway rejected {} {}: {} [cid={}]", exchange.getRequest().getMethod(),
                exchange.getRequest().getPath().value(), message,
                (Object) exchange.getAttribute(GatewayErrorWriter.CORRELATION_ATTRIBUTE));
        return GatewayErrorWriter.write(exchange, objectMapper, HttpStatus.UNAUTHORIZED, code, message);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
