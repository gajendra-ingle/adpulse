package com.adpulse.common.pricing;

import com.adpulse.common.event.AdEvent;
import com.adpulse.common.event.AdEventType;
import com.adpulse.common.event.BidType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CostCalculatorTest {

    @Test
    void cpmImpressionCostsOneThousandthOfBid() {
        assertThat(CostCalculator.costOf(event(AdEventType.IMPRESSION, BidType.CPM, "2.50")))
                .isEqualByComparingTo("0.0025");
    }

    @Test
    void cpmClickIsFree() {
        assertThat(CostCalculator.costOf(event(AdEventType.CLICK, BidType.CPM, "2.50"))).isZero();
    }

    @Test
    void cpcClickCostsFullBid() {
        assertThat(CostCalculator.costOf(event(AdEventType.CLICK, BidType.CPC, "0.75")))
                .isEqualByComparingTo("0.75");
    }

    @Test
    void cpcImpressionIsFree() {
        assertThat(CostCalculator.costOf(event(AdEventType.IMPRESSION, BidType.CPC, "0.75"))).isZero();
    }

    private static AdEvent event(AdEventType type, BidType bidType, String bid) {
        return new AdEvent(UUID.randomUUID(), type, "imp-1", 1L, 2L, 3L, bidType, new BigDecimal(bid),
                "home-top", "IN", "MOBILE", Instant.now());
    }
}
