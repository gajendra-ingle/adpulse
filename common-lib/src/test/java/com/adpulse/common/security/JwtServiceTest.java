package com.adpulse.common.security;

import com.adpulse.common.exception.AdPulseException;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "unit-test-secret-that-is-at-least-32-bytes-long!";

    private final JwtService jwtService = new JwtService(new JwtProperties(SECRET, "adpulse-auth", Duration.ofMinutes(5)));

    @Test
    void generatedTokenCanBeParsedBack() {
        String token = jwtService.generateAccessToken(42L, "jane@example.com", "ADVERTISER");

        AuthenticatedUser user = jwtService.parseAccessToken(token);

        assertThat(user.id()).isEqualTo(42L);
        assertThat(user.email()).isEqualTo("jane@example.com");
        assertThat(user.role()).isEqualTo("ADVERTISER");
        assertThat(user.isAdmin()).isFalse();
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtService.generateAccessToken(42L, "jane@example.com", "ADVERTISER");
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");

        assertThatThrownBy(() -> jwtService.parseAccessToken(tampered))
                .isInstanceOf(AdPulseException.class)
                .hasMessageContaining("invalid");
    }

    @Test
    void tokenFromAnotherIssuerIsRejected() {
        JwtService other = new JwtService(new JwtProperties(SECRET, "someone-else", Duration.ofMinutes(5)));
        String token = other.generateAccessToken(1L, "x@example.com", "ADMIN");

        assertThatThrownBy(() -> jwtService.parseAccessToken(token)).isInstanceOf(AdPulseException.class);
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = new JwtService(new JwtProperties(SECRET, "adpulse-auth", Duration.ofSeconds(-5)));
        String token = shortLived.generateAccessToken(1L, "x@example.com", "ADMIN");

        assertThatThrownBy(() -> jwtService.parseAccessToken(token))
                .isInstanceOf(AdPulseException.class)
                .hasMessageContaining("expired");
    }

    @Test
    void shortSecretFailsFastAtStartup() {
        assertThatThrownBy(() -> new JwtService(new JwtProperties("too-short", "adpulse-auth", Duration.ofMinutes(5))))
                .isInstanceOf(IllegalStateException.class);
    }
}
