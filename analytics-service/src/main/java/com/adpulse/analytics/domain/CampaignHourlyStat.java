package com.adpulse.analytics.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class CampaignHourlyStat {
    private Long campaignId;
    private OffsetDateTime statHour;
    private Long advertiserId;
    private long impressions;
    private long clicks;
    private BigDecimal spend;
}
