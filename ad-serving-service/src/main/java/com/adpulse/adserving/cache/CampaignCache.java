package com.adpulse.adserving.cache;

import com.adpulse.common.contract.ServableCampaign;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class CampaignCache {

    public record Snapshot(Map<Long, ServableCampaign> campaigns, Instant loadedAt) {
    }

    private final AtomicReference<Snapshot> snapshot = new AtomicReference<>(new Snapshot(Map.of(), null));

    public CampaignCache(MeterRegistry meterRegistry) {
        Gauge.builder("adpulse.campaign.cache.size", this, CampaignCache::size)
                .description("Campaigns currently eligible for serving")
                .register(meterRegistry);
    }

    public void replaceAll(List<ServableCampaign> campaigns) {
        Map<Long, ServableCampaign> byId = campaigns.stream()
                .collect(Collectors.toUnmodifiableMap(ServableCampaign::id, Function.identity(), (a, b) -> a));
        snapshot.set(new Snapshot(byId, Instant.now()));
    }

    public boolean evict(Long campaignId) {
        while (true) {
            Snapshot current = snapshot.get();
            if (!current.campaigns().containsKey(campaignId)) {
                return false;
            }
            Map<Long, ServableCampaign> copy = new HashMap<>(current.campaigns());
            copy.remove(campaignId);
            if (snapshot.compareAndSet(current, new Snapshot(Map.copyOf(copy), current.loadedAt()))) {
                return true;
            }
        }
    }

    public Collection<ServableCampaign> campaigns() {
        return snapshot.get().campaigns().values();
    }

    public int size() {
        return snapshot.get().campaigns().size();
    }

    public Instant loadedAt() {
        return snapshot.get().loadedAt();
    }
}
