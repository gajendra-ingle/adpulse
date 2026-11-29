package com.adpulse.campaign.dto;

import com.adpulse.campaign.domain.Campaign;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record CampaignResponse(
        Long id,
        Long advertiserId,
        String name,
        String status,
        String bidType,
        BigDecimal bidAmount,
        BigDecimal totalBudget,
        BigDecimal spentAmount,
        BigDecimal remainingBudget,
        LocalDate startDate,
        LocalDate endDate,
        List<String> targetCountries,
        List<String> targetDevices,
        List<String> targetCategories,
        int version,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {

    public static CampaignResponse from(Campaign c) {
        return new CampaignResponse(
                c.getId(), c.getAdvertiserId(), c.getName(), c.getStatus().name(), c.getBidType().name(),
                c.getBidAmount(), c.getTotalBudget(), c.getSpentAmount(), c.remainingBudget(),
                c.getStartDate(), c.getEndDate(),
                List.copyOf(c.getTargetCountries()), List.copyOf(c.getTargetDevices()), List.copyOf(c.getTargetCategories()),
                c.getVersion(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
