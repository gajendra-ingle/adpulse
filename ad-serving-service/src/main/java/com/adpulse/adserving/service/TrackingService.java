package com.adpulse.adserving.service;

import com.adpulse.adserving.tracking.TrackingPayload;
import com.adpulse.adserving.tracking.TrackingTokenService;
import com.adpulse.common.event.AdEvent;
import com.adpulse.common.event.AdEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingService {

    private final TrackingTokenService tokenService;
    private final AdEventPublisher publisher;

    public void recordImpression(String token) {
        TrackingPayload payload = tokenService.verify(token);
        publisher.publish(toEvent(payload, AdEventType.IMPRESSION));
    }

    // return the landing URL to redirect the user to
    public String recordClick(String token) {
        TrackingPayload payload = tokenService.verify(token);
        publisher.publish(toEvent(payload, AdEventType.CLICK));
        log.debug("Click recorded: impressionId={}, campaignId={}", payload.impressionId(), payload.campaignId());
        return payload.landingUrl();
    }


    private static AdEvent toEvent(TrackingPayload p, AdEventType type) {
        UUID eventId = UUID.nameUUIDFromBytes((p.impressionId() + ":" + type.name()).getBytes(StandardCharsets.UTF_8));
        return new AdEvent(eventId, type, p.impressionId(), p.campaignId(), p.creativeId(), p.advertiserId(),
                p.bidType(), p.bidAmount(), p.placementId(), p.country(), p.device(), Instant.now());
    }
}
