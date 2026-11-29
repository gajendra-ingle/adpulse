package com.adpulse.adserving.dto;

public record AdResponse(
        String impressionId,
        Long campaignId,
        Long creativeId,
        String title,
        String description,
        String imageUrl,
        String size,
        String impressionUrl,
        String clickUrl) {
}
