package com.adpulse.adserving.cache;

import com.adpulse.common.contract.ServableCampaign;
import com.adpulse.common.web.CorrelationConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;


@Slf4j
@Component
@RequiredArgsConstructor
public class CampaignCacheRefresher {

    private final CampaignCatalogLoader loader;
    private final CampaignCache cache;

    @EventListener(ApplicationReadyEvent.class)
    public void warmUp() {
        refresh("startup");
    }

    @Scheduled(fixedDelayString = "${adpulse.ad-serving.cache-refresh-interval-ms:30000}", initialDelayString = "${adpulse.ad-serving.cache-refresh-interval-ms:30000}")
    public void scheduledRefresh() {
        refresh("scheduled");
    }

    public synchronized void refresh(String trigger) {
        MDC.put(CorrelationConstants.MDC_KEY, "cache-refresh-" + UUID.randomUUID());
        long start = System.nanoTime();
        try {
            List<ServableCampaign> campaigns = loader.load();
            cache.replaceAll(campaigns);
            int creatives = campaigns.stream().mapToInt(c -> c.creatives().size()).sum();
            log.info("Campaign cache refreshed: trigger={}, campaigns={}, creatives={}, took={} ms", trigger, campaigns.size(), creatives, (System.nanoTime() - start) / 1_000_000);
        } catch (Exception ex) {
            log.warn("Campaign cache refresh failed (trigger={}); still serving the snapshot from {} with {} campaign(s): {}", trigger, cache.loadedAt(), cache.size(), ex.toString());
        } finally {
            MDC.remove(CorrelationConstants.MDC_KEY);
        }
    }
}
