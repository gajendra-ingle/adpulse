package com.adpulse.adserving.tracking;

import com.adpulse.adserving.config.AdServingProperties;
import com.adpulse.common.event.BidType;
import com.adpulse.common.exception.AdPulseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TrackingTokenServiceTest {

    private static final String SECRET = "unit-test-tracking-secret-32-bytes-or-more!!";

    private final TrackingTokenService service = new TrackingTokenService(
            new AdServingProperties("http://localhost:8080", SECRET, Duration.ofHours(24), 0.01), new ObjectMapper());

    @Test
    void signedTokenRoundTrips() {
        TrackingPayload payload = payload(Instant.now().getEpochSecond());

        TrackingPayload verified = service.verify(service.sign(payload));

        assertThat(verified).isEqualTo(payload);
    }

    @Test
    void tamperedPayloadIsRejected() {
        String token = service.sign(payload(Instant.now().getEpochSecond()));
        String forged = "x" + token.substring(1);

        assertThatThrownBy(() -> service.verify(forged))
                .isInstanceOf(AdPulseException.class)
                .hasMessageContaining("invalid");
    }

    @Test
    void expiredTokenIsRejected() {
        String token = service.sign(payload(Instant.now().minus(Duration.ofDays(2)).getEpochSecond()));

        assertThatThrownBy(() -> service.verify(token))
                .isInstanceOf(AdPulseException.class)
                .hasMessageContaining("expired");
    }

    @Test
    void garbageIsRejected() {
        assertThatThrownBy(() -> service.verify("not-a-token")).isInstanceOf(AdPulseException.class);
    }

    private static TrackingPayload payload(long issuedAt) {
        return new TrackingPayload("imp-123", 10L, 20L, 30L, BidType.CPM, new BigDecimal("2.5000"),
                "home-top", "IN", "MOBILE", "https://shop.example.com/sale", issuedAt);
    }
}
