package com.adpulse.adserving.messaging;

import com.adpulse.adserving.cache.CampaignCache;
import com.adpulse.adserving.cache.CampaignCacheRefresher;
import com.adpulse.common.event.CampaignStatusEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class CampaignStatusListener {

    private final CampaignCache cache;
    private final CampaignCacheRefresher refresher;

    @KafkaListener(
            topics = "${adpulse.kafka.topics.campaign-status}",
            groupId = "${spring.application.name}-${random.uuid}",
            properties = {"auto.offset.reset=latest"})
    public void onCampaignStatus(CampaignStatusEvent event) {
        log.info("Campaign status event received: campaignId={}, {} -> {}, reason={}", event.campaignId(), event.previousStatus(), event.newStatus(), event.reason());

        if (!"ACTIVE".equals(event.newStatus()) && cache.evict(event.campaignId())) {
            log.info("Campaign removed from serving cache: campaignId={}", event.campaignId());
        }
        refresher.refresh("campaign-status-event");
    }
}
