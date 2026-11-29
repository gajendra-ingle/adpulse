package com.adpulse.analytics.dto;

import java.time.LocalDate;
import java.util.List;

public record SummaryResponse(
        Long advertiserId,
        LocalDate from,
        LocalDate to,
        Metrics totals,
        List<CampaignLine> campaigns) {

    public record CampaignLine(Long campaignId, Metrics metrics) {
    }
}
