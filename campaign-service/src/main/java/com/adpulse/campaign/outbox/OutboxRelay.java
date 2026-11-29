package com.adpulse.campaign.outbox;

import com.adpulse.campaign.domain.OutboxEvent;
import com.adpulse.campaign.mapper.OutboxMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class OutboxRelay {

    private final OutboxMapper outboxMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;
    private final int batchSize;
    private final int maxAttempts;
    private final long sendTimeoutMs;
    private final int retentionDays;

    public OutboxRelay(OutboxMapper outboxMapper,
                       KafkaTemplate<String, Object> kafkaTemplate,
                       ObjectMapper objectMapper,
                       TransactionTemplate transactionTemplate,
                       @Value("${adpulse.outbox.batch-size:100}") int batchSize,
                       @Value("${adpulse.outbox.max-attempts:10}") int maxAttempts,
                       @Value("${adpulse.outbox.send-timeout-ms:5000}") long sendTimeoutMs,
                       @Value("${adpulse.outbox.retention-days:7}") int retentionDays) {
        this.outboxMapper = outboxMapper;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.transactionTemplate = transactionTemplate;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
        this.sendTimeoutMs = sendTimeoutMs;
        this.retentionDays = retentionDays;
    }

    @Scheduled(fixedDelayString = "${adpulse.outbox.poll-interval-ms:1000}")
    public void publishPending() {
        Integer published = transactionTemplate.execute(status -> {
            List<OutboxEvent> batch = outboxMapper.lockNextBatch(batchSize, maxAttempts);
            int sent = 0;
            for (OutboxEvent event : batch) {
                try {
                    JsonNode payload = objectMapper.readTree(event.getPayload());
                    kafkaTemplate.send(event.getTopic(), event.getAggregateId(), payload)
                            .get(sendTimeoutMs, TimeUnit.MILLISECONDS);
                    outboxMapper.markPublished(event.getId());
                    sent++;
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    outboxMapper.markFailed(event.getId(), "interrupted");
                    break;
                } catch (Exception ex) {
                    outboxMapper.markFailed(event.getId(), ex.getClass().getSimpleName() + ": " + ex.getMessage());
                    int attempt = event.getAttempts() + 1;
                    if (attempt >= maxAttempts) {
                        log.error("Outbox event gave up after {} attempts and needs manual action: id={}, type={}, topic={}",
                                attempt, event.getId(), event.getEventType(), event.getTopic(), ex);
                    } else {
                        log.warn("Outbox publish failed, will retry: id={}, type={}, attempt={}, error={}",
                                event.getId(), event.getEventType(), attempt, ex.getMessage());
                    }
                    break;
                }
            }
            return sent;
        });
        if (published != null && published > 0) {
            log.info("Outbox relay published {} event(s)", published);
        }
    }

    @Scheduled(cron = "${adpulse.outbox.cleanup-cron:0 15 3 * * *}")
    public void purgePublished() {
        Integer deleted = transactionTemplate.execute(s ->
                outboxMapper.deletePublishedBefore(OffsetDateTime.now(ZoneOffset.UTC).minusDays(retentionDays)));
        log.info("Outbox clean-up removed {} published event(s) older than {} days", deleted, retentionDays);
    }
}
