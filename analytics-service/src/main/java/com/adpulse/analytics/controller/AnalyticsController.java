package com.adpulse.analytics.controller;

import com.adpulse.analytics.dto.CampaignReportResponse;
import com.adpulse.analytics.dto.SummaryResponse;
import com.adpulse.analytics.service.ReportService;
import com.adpulse.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Tag(name = "Analytics")
@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
public class AnalyticsController {

    private final ReportService reportService;

    @Operation(summary = "Hourly impressions, clicks, spend, CTR, eCPM and CPC for one campaign")
    @GetMapping("/campaigns/{campaignId}")
    public CampaignReportResponse campaignReport(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable @Positive Long campaignId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.campaignReport(user, campaignId, from, to);
    }

    @Operation(summary = "Per-campaign totals (advertisers see their own, admins can filter by advertiserId)")
    @GetMapping("/summary")
    public SummaryResponse summary(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) @Positive Long advertiserId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportService.summary(user, advertiserId, from, to);
    }
}
