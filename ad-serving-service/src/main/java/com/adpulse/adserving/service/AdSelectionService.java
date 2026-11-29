package com.adpulse.adserving.service;

import com.adpulse.adserving.cache.CampaignCache;
import com.adpulse.adserving.config.AdServingProperties;
import com.adpulse.adserving.dto.AdRequest;
import com.adpulse.adserving.dto.AdResponse;
import com.adpulse.adserving.tracking.TrackingPayload;
import com.adpulse.adserving.tracking.TrackingTokenService;
import com.adpulse.common.contract.ServableCampaign;
import com.adpulse.common.contract.ServableCreative;
import com.adpulse.common.event.BidType;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@Service
public class AdSelectionService {

    private static final BigDecimal ONE_THOUSAND = BigDecimal.valueOf(1000);

    private final CampaignCache cache;
    private final TrackingTokenService tokenService;
    private final AdServingProperties properties;
    private final BigDecimal expectedCtr;
    private final Counter filled;
    private final Counter noFill;

    public AdSelectionService(CampaignCache cache, TrackingTokenService tokenService, AdServingProperties properties, MeterRegistry meterRegistry) {
        this.cache = cache;
        this.tokenService = tokenService;
        this.properties = properties;
        this.expectedCtr = BigDecimal.valueOf(properties.defaultCtr());
        this.filled = Counter.builder("adpulse.ad.requests").tag("result", "filled").register(meterRegistry);
        this.noFill = Counter.builder("adpulse.ad.requests").tag("result", "no_fill").register(meterRegistry);
    }

    private record Candidate(ServableCampaign campaign, List<ServableCreative> creatives, BigDecimal ecpm) {
    }

    public Optional<AdResponse> selectAd(AdRequest request) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        Candidate best = null;

        for (ServableCampaign campaign : cache.campaigns()) {
            if (!isLive(campaign, today) || !matchesTargeting(campaign, request)) {
                continue;
            }
            List<ServableCreative> creatives = eligibleCreatives(campaign, request.size());
            if (creatives.isEmpty()) {
                continue;
            }
            BigDecimal ecpm = effectiveCpm(campaign);
            if (best == null || ecpm.compareTo(best.ecpm()) > 0) {
                best = new Candidate(campaign, creatives, ecpm);
            }
        }

        if (best == null) {
            noFill.increment();
            log.debug("No eligible ad: placementId={}, country={}, device={}, category={}, size={}", request.placementId(), request.country(), request.device(), request.category(), request.size());
            return Optional.empty();
        }

        ServableCampaign campaign = best.campaign();
        ServableCreative creative = best.creatives().get(ThreadLocalRandom.current().nextInt(best.creatives().size()));
        String impressionId = UUID.randomUUID().toString();

        String token = tokenService.sign(new TrackingPayload(
                impressionId, campaign.id(), creative.id(), campaign.advertiserId(),
                campaign.bidType(), campaign.bidAmount(), request.placementId(), request.country(),
                request.device() == null ? null : request.device().name(),
                creative.landingUrl(), Instant.now().getEpochSecond()));

        String base = properties.trackingBaseUrl();
        filled.increment();
        log.debug("Ad selected: impressionId={}, campaignId={}, creativeId={}, ecpm={}, placementId={}", impressionId, campaign.id(), creative.id(), best.ecpm(), request.placementId());

        return Optional.of(new AdResponse(
                impressionId, campaign.id(), creative.id(), creative.title(), creative.description(),
                creative.imageUrl(), creative.size(),
                base + "/api/v1/track/impression?t=" + token,
                base + "/api/v1/track/click?t=" + token));
    }

    private static boolean isLive(ServableCampaign c, LocalDate today) {
        return !today.isBefore(c.startDate()) && !today.isAfter(c.endDate());
    }

    private static boolean matchesTargeting(ServableCampaign c, AdRequest r) {
        return matches(c.targetCountries(), r.country())
                && matches(c.targetDevices(), r.device() == null ? null : r.device().name())
                && matches(c.targetCategories(), r.category());
    }

    private static boolean matches(List<String> targets, String value) {
        if (targets == null || targets.isEmpty()) {
            return true;
        }
        return value != null && targets.stream().anyMatch(t -> t.equalsIgnoreCase(value));
    }

    private static List<ServableCreative> eligibleCreatives(ServableCampaign c, String size) {
        if (size == null) {
            return c.creatives();
        }
        return c.creatives().stream().filter(cr -> size.equalsIgnoreCase(cr.size())).toList();
    }

    private BigDecimal effectiveCpm(ServableCampaign c) {
        return c.bidType() == BidType.CPM
                ? c.bidAmount()
                : c.bidAmount().multiply(expectedCtr).multiply(ONE_THOUSAND);
    }
}
