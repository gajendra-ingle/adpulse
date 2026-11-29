package com.adpulse.common.pricing;

import com.adpulse.common.event.AdEvent;
import com.adpulse.common.event.BidType;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CostCalculator {

    public static final int SCALE = 6;
    private static final BigDecimal ONE_THOUSAND = BigDecimal.valueOf(1000);

    private CostCalculator() {
    }

    public static BigDecimal costOf(AdEvent event) {
        if (event.bidType() == null || event.bidAmount() == null || event.eventType() == null) {
            return BigDecimal.ZERO;
        }
        return switch (event.eventType()) {
            case IMPRESSION -> event.bidType() == BidType.CPM
                    ? event.bidAmount().divide(ONE_THOUSAND, SCALE, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            case CLICK -> event.bidType() == BidType.CPC
                    ? event.bidAmount().setScale(SCALE, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
        };
    }
}
