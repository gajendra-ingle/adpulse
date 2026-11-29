package com.adpulse.adserving.service;

import com.adpulse.common.event.AdEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AdEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;
    private final Counter published;
    private final Counter failed;

    public AdEventPublisher(KafkaTemplate<String, Object> kafkaTemplate,
                            @Value("${adpulse.kafka.topics.ad-events}") String topic,
                            MeterRegistry meterRegistry) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.published = Counter.builder("adpulse.ad.events.published").register(meterRegistry);
        this.failed = Counter.builder("adpulse.ad.events.publish.failed").register(meterRegistry);
    }

    public void publish(AdEvent event) {
        // key = campaignId keeps events for one campaign in order on one partition
        kafkaTemplate.send(topic, String.valueOf(event.campaignId()), event).whenComplete((result, ex) -> {
            if (ex != null) {
                failed.increment();
                log.error("Failed to publish ad event: eventId={}, type={}, campaignId={}", event.eventId(), event.eventType(), event.campaignId(), ex);

            } else {
                published.increment();
                log.debug("Ad event published: eventId={}, type={}, partition={}, offset={}",
                        event.eventId(), event.eventType(),
                        result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
            }
        });
    }
}
