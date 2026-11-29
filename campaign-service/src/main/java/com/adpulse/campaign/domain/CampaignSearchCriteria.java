package com.adpulse.campaign.domain;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CampaignSearchCriteria {
    private final Long advertiserId;
    private final CampaignStatus status;
    private final String nameContains;
    private final int limit;
    private final long offset;
}
