package com.adpulse.common.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.ConsumerRecordRecoverer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Configuration
@ConditionalOnClass(name = "org.springframework.kafka.core.KafkaTemplate")
public class KafkaErrorHandlingConfig {

    @Bean
    public CommonErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> jsonTemplate,
                                                KafkaProperties kafkaProperties,
                                                @Value("${adpulse.kafka.retry.initial-interval-ms:500}") long initialInterval,
                                                @Value("${adpulse.kafka.retry.max-elapsed-ms:10000}") long maxElapsed) {
        var bytesTemplate = new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(
                kafkaProperties.buildProducerProperties(null), new StringSerializer(), new ByteArraySerializer()));

        Map<Class<?>, KafkaOperations<?, ?>> templates = new LinkedHashMap<>();
        templates.put(byte[].class, bytesTemplate);
        templates.put(Object.class, jsonTemplate);
        DeadLetterPublishingRecoverer dltRecoverer = new DeadLetterPublishingRecoverer(templates);

        ConsumerRecordRecoverer loggingRecoverer = (record, ex) -> {
            log.error("Kafka record failed after retries, sending to DLT: topic={}, partition={}, offset={}, key={}, error={}",
                    record.topic(), record.partition(), record.offset(), record.key(), rootMessage(ex));
            dltRecoverer.accept(record, ex);
        };

        ExponentialBackOff backOff = new ExponentialBackOff(initialInterval, 2.0);
        backOff.setMaxElapsedTime(maxElapsed);

        DefaultErrorHandler handler = new DefaultErrorHandler(loggingRecoverer, backOff);
        handler.addNotRetryableExceptions(IllegalArgumentException.class, jakarta.validation.ValidationException.class);
        handler.setRetryListeners((record, ex, attempt) ->
                log.warn("Kafka record processing failed, retrying: topic={}, offset={}, attempt={}, error={}",
                        record.topic(), record.offset(), attempt, rootMessage(ex)));
        return handler;
    }

    private static String rootMessage(Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        return root.getClass().getSimpleName() + ": " + root.getMessage();
    }
}
