package com.adpulse.campaign.service;

import com.adpulse.campaign.domain.CampaignStatus;
import com.adpulse.campaign.domain.SpendResult;
import com.adpulse.campaign.mapper.CampaignMapper;
import com.adpulse.campaign.mapper.ProcessedEventMapper;
import com.adpulse.common.event.AdEvent;
import com.adpulse.common.pricing.CostCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@Service
@RequiredArgsConstructor
public class BudgetService {

    private final CampaignMapper campaignMapper;
    private final ProcessedEventMapper processedEventMapper;
    private final CampaignEventPublisher eventPublisher;

    @Transactional
    public void applySpend(AdEvent event) {
        event.validate();

        if (processedEventMapper.markProcessed(event.eventId().toString()) == 0) {
            log.debug("Duplicate ad event ignored: eventId={}", event.eventId());
            return;
        }

        BigDecimal cost = CostCalculator.costOf(event);
        if (cost.signum() == 0) {
            return;
        }

        SpendResult result = campaignMapper.addSpend(event.campaignId(), cost);
        if (result == null) {
            log.warn("Spend for unknown campaign ignored: campaignId={}, eventId={}", event.campaignId(), event.eventId());
            return;
        }

        boolean justExhausted = result.getStatus() == CampaignStatus.EXHAUSTED
                && result.getSpentAmount().subtract(cost).compareTo(result.getTotalBudget()) < 0;
        if (justExhausted) {
            eventPublisher.statusChanged(result.getId(), result.getAdvertiserId(),
                    CampaignStatus.ACTIVE.name(), CampaignStatus.EXHAUSTED.name(), "Budget exhausted");
            log.info("Campaign budget exhausted: campaignId={}, spent={}, budget={}",
                    result.getId(), result.getSpentAmount().toPlainString(), result.getTotalBudget().toPlainString());
        }
    }

    @Scheduled(cron = "${adpulse.dedup.cleanup-cron:0 45 3 * * *}")
    @Transactional
    public void purgeProcessedEvents() {
        int deleted = processedEventMapper.deleteOlderThan(OffsetDateTime.now(ZoneOffset.UTC).minusDays(7));
        log.info("Processed-event dedup records purged: count={}", deleted);
    }
}
