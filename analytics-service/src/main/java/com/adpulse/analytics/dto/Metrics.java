package com.adpulse.analytics.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Metrics(long impressions, long clicks, BigDecimal spend, BigDecimal ctrPercent, BigDecimal ecpm, BigDecimal averageCpc) {

    private static final int SCALE = 4;

    public static Metrics of(long impressions, long clicks, BigDecimal spend) {
        BigDecimal safeSpend = spend == null ? BigDecimal.ZERO : spend;
        BigDecimal ctr = impressions == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(clicks).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(impressions), SCALE, RoundingMode.HALF_UP);
        BigDecimal ecpm = impressions == 0 ? BigDecimal.ZERO
                : safeSpend.multiply(BigDecimal.valueOf(1000)).divide(BigDecimal.valueOf(impressions), SCALE, RoundingMode.HALF_UP);
        BigDecimal cpc = clicks == 0 ? BigDecimal.ZERO
                : safeSpend.divide(BigDecimal.valueOf(clicks), SCALE, RoundingMode.HALF_UP);
        return new Metrics(impressions, clicks, safeSpend.setScale(SCALE, RoundingMode.HALF_UP), ctr, ecpm, cpc);
    }
}
