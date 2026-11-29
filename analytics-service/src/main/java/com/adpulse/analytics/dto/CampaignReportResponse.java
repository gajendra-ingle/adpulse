package com.adpulse.analytics.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record CampaignReportResponse(
        Long campaignId,
        LocalDate from,
        LocalDate to,
        Metrics totals,
        List<HourlyPoint> hourly) {

    public record HourlyPoint(OffsetDateTime hour, Metrics metrics) {
    }
}
