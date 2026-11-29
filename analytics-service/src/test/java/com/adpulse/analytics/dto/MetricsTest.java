package com.adpulse.analytics.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MetricsTest {

    @Test
    void computesCtrEcpmAndCpc() {
        Metrics m = Metrics.of(2000, 50, new BigDecimal("10.00"));

        assertThat(m.ctrPercent()).isEqualByComparingTo("2.5");
        assertThat(m.ecpm()).isEqualByComparingTo("5.0");
        assertThat(m.averageCpc()).isEqualByComparingTo("0.2");
    }

    @Test
    void zeroTrafficDoesNotDivideByZero() {
        Metrics m = Metrics.of(0, 0, null);

        assertThat(m.ctrPercent()).isZero();
        assertThat(m.ecpm()).isZero();
        assertThat(m.averageCpc()).isZero();
        assertThat(m.spend()).isZero();
    }
}
