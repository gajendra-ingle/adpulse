package com.adpulse.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AdEvent(
        UUID eventId,
        AdEventType eventType,
        String impressionId,
        Long campaignId,
        Long creativeId,
        Long advertiserId,
        BidType bidType,
        BigDecimal bidAmount,
        String placementId,
        String country,
        String device,
        Instant occurredAt) {

    public void validate() {
        if (eventId == null || eventType == null || campaignId == null || advertiserId == null || occurredAt == null) {
            throw new IllegalArgumentException("AdEvent is missing mandatory fields: " + eventId);
        }
    }
}
