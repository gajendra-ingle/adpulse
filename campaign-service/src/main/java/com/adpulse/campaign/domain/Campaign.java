package com.adpulse.campaign.domain;

import com.adpulse.common.event.BidType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class Campaign {
    private Long id;
    private Long advertiserId;
    private String name;
    private CampaignStatus status;
    private BidType bidType;
    private BigDecimal bidAmount;
    private BigDecimal totalBudget;
    private BigDecimal spentAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<String> targetCountries = new ArrayList<>();
    private List<String> targetDevices = new ArrayList<>();
    private List<String> targetCategories = new ArrayList<>();
    private int version;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private List<Creative> creatives = new ArrayList<>();

    public BigDecimal remainingBudget() {
        return totalBudget.subtract(spentAmount).max(BigDecimal.ZERO);
    }
}
