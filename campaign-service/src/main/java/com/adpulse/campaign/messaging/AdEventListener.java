package com.adpulse.campaign.messaging;

import com.adpulse.campaign.service.BudgetService;
import com.adpulse.common.event.AdEvent;
import com.adpulse.common.web.CorrelationConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;


@Slf4j
@Component
@RequiredArgsConstructor
public class AdEventListener {

    private final BudgetService budgetService;

    @KafkaListener(topics = "${adpulse.kafka.topics.ad-events}", groupId = "${adpulse.kafka.consumer-group}")
    public void onAdEvent(@Payload AdEvent event,
                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                          @Header(KafkaHeaders.OFFSET) long offset) {
        MDC.put(CorrelationConstants.EVENT_MDC_KEY, String.valueOf(event.eventId()));
        try {
            log.debug("Ad event received: eventId={}, type={}, campaignId={}, partition={}, offset={}", event.eventId(), event.eventType(), event.campaignId(), partition, offset);
            budgetService.applySpend(event);
        } finally {
            MDC.remove(CorrelationConstants.EVENT_MDC_KEY);
        }
    }
}
