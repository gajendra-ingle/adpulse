package com.adpulse.analytics.service;

import com.adpulse.analytics.domain.CampaignHourlyStat;
import com.adpulse.analytics.mapper.ProcessedEventMapper;
import com.adpulse.analytics.mapper.StatsMapper;
import com.adpulse.common.event.AdEvent;
import com.adpulse.common.event.AdEventType;
import com.adpulse.common.pricing.CostCalculator;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;


@Slf4j
@Service
public class EventAggregationService {

    private final StatsMapper statsMapper;
    private final ProcessedEventMapper processedEventMapper;
    private final Counter aggregated;
    private final Counter duplicates;

    public EventAggregationService(StatsMapper statsMapper, ProcessedEventMapper processedEventMapper, MeterRegistry meterRegistry) {
        this.statsMapper = statsMapper;
        this.processedEventMapper = processedEventMapper;
        this.aggregated = Counter.builder("adpulse.analytics.events.aggregated").register(meterRegistry);
        this.duplicates = Counter.builder("adpulse.analytics.events.duplicate").register(meterRegistry);
    }

    @Transactional
    public void aggregate(AdEvent event) {
        event.validate();

        if (processedEventMapper.markProcessed(event.eventId().toString()) == 0) {
            duplicates.increment();
            log.debug("Duplicate ad event ignored: eventId={}", event.eventId());
            return;
        }

        CampaignHourlyStat delta = new CampaignHourlyStat();
        delta.setCampaignId(event.campaignId());
        delta.setAdvertiserId(event.advertiserId());
        delta.setStatHour(event.occurredAt().truncatedTo(ChronoUnit.HOURS).atOffset(ZoneOffset.UTC));
        delta.setImpressions(event.eventType() == AdEventType.IMPRESSION ? 1 : 0);
        delta.setClicks(event.eventType() == AdEventType.CLICK ? 1 : 0);
        delta.setSpend(CostCalculator.costOf(event));
        statsMapper.upsertHourly(delta);

        aggregated.increment();
        log.debug("Ad event aggregated: eventId={}, type={}, campaignId={}, hour={}", event.eventId(), event.eventType(), event.campaignId(), delta.getStatHour());
    }

    @Scheduled(cron = "${adpulse.dedup.cleanup-cron:0 45 3 * * *}")
    @Transactional
    public void purgeProcessedEvents() {
        int deleted = processedEventMapper.deleteOlderThan(OffsetDateTime.now(ZoneOffset.UTC).minusDays(7));
        log.info("Processed-event dedup records purged: count={}", deleted);
    }
}
