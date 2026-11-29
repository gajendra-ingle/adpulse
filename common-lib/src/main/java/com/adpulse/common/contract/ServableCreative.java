package com.adpulse.common.contract;

public record ServableCreative(
        Long id,
        String title,
        String description,
        String imageUrl,
        String landingUrl,
        String size) {
}
