package com.adpulse.analytics.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class CampaignTotals {
    private Long campaignId;
    private long impressions;
    private long clicks;
    private BigDecimal spend;
}
