package com.adpulse.campaign.dto;

import com.adpulse.campaign.domain.Creative;

import java.time.OffsetDateTime;

public record CreativeResponse(
        Long id,
        Long campaignId,
        String name,
        String title,
        String description,
        String imageUrl,
        String landingUrl,
        String size,
        String status,
        OffsetDateTime createdAt) {

    public static CreativeResponse from(Creative c) {
        return new CreativeResponse(c.getId(), c.getCampaignId(), c.getName(), c.getTitle(), c.getDescription(),
                c.getImageUrl(), c.getLandingUrl(), c.getSize(), c.getStatus().name(), c.getCreatedAt());
    }
}
