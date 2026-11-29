package com.adpulse.common.event;

import java.time.Instant;
import java.util.UUID;

public record CampaignStatusEvent(
        UUID eventId,
        Long campaignId,
        Long advertiserId,
        String previousStatus,
        String newStatus,
        String reason,
        Instant occurredAt) {
}
