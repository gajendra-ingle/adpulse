package com.adpulse.campaign.service;

import com.adpulse.campaign.outbox.OutboxService;
import com.adpulse.common.event.CampaignStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CampaignEventPublisher {

    private static final String AGGREGATE = "Campaign";

    private final OutboxService outboxService;

    @Value("${adpulse.kafka.topics.campaign-status}")
    private String campaignStatusTopic;

    public void statusChanged(Long campaignId, Long advertiserId, String previous, String next, String reason) {
        CampaignStatusEvent event = new CampaignStatusEvent(
                UUID.randomUUID(), campaignId, advertiserId, previous, next, reason, Instant.now());
        outboxService.enqueue(AGGREGATE, String.valueOf(campaignId), "CampaignStatusChanged", campaignStatusTopic, event);
    }
}
