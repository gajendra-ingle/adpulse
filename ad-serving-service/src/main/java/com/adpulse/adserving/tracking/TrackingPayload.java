package com.adpulse.adserving.tracking;

import com.adpulse.common.event.BidType;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;


public record TrackingPayload(
        @JsonProperty("imp") String impressionId,
        @JsonProperty("cid") Long campaignId,
        @JsonProperty("crid") Long creativeId,
        @JsonProperty("aid") Long advertiserId,
        @JsonProperty("bt") BidType bidType,
        @JsonProperty("bid") BigDecimal bidAmount,
        @JsonProperty("pl") String placementId,
        @JsonProperty("ctry") String country,
        @JsonProperty("dev") String device,
        @JsonProperty("url") String landingUrl,
        @JsonProperty("iat") long issuedAtEpochSecond) {
}
