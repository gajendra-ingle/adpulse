package com.adpulse.adserving.dto;

import com.adpulse.common.event.DeviceType;

import java.util.Locale;

public record AdRequest(String placementId, String country, DeviceType device, String category, String size) {

    public static AdRequest of(String placementId, String country, DeviceType device, String category, String size) {
        return new AdRequest(
                placementId.trim(),
                country == null ? null : country.trim().toUpperCase(Locale.ROOT),
                device,
                category == null ? null : category.trim().toLowerCase(Locale.ROOT),
                size == null ? null : size.trim().toLowerCase(Locale.ROOT));
    }
}
