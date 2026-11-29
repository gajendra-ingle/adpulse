package com.adpulse.campaign.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class SpendResult {
    private Long id;
    private Long advertiserId;
    private CampaignStatus status;
    private BigDecimal spentAmount;
    private BigDecimal totalBudget;
}
