package com.adpulse.analytics.service;

import com.adpulse.analytics.domain.CampaignHourlyStat;
import com.adpulse.analytics.domain.CampaignTotals;
import com.adpulse.analytics.dto.CampaignReportResponse;
import com.adpulse.analytics.dto.Metrics;
import com.adpulse.analytics.dto.SummaryResponse;
import com.adpulse.analytics.mapper.StatsMapper;
import com.adpulse.common.exception.ResourceNotFoundException;
import com.adpulse.common.security.AuthenticatedUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class ReportService {

    private final StatsMapper statsMapper;
    private final int maxRangeDays;

    public ReportService(StatsMapper statsMapper, @Value("${adpulse.analytics.max-range-days:92}") int maxRangeDays) {
        this.statsMapper = statsMapper;
        this.maxRangeDays = maxRangeDays;
    }

    @Transactional(readOnly = true)
    public CampaignReportResponse campaignReport(AuthenticatedUser user, Long campaignId, LocalDate from, LocalDate to) {
        DateRange range = DateRange.resolve(from, to, maxRangeDays);

        if (!user.isAdmin()) {
            Long owner = statsMapper.findCampaignOwner(campaignId);
            if (owner != null && !Objects.equals(owner, user.id())) {
                log.warn("SECURITY: userId={} requested analytics of campaignId={} owned by advertiserId={}", user.id(), campaignId, owner);
                throw new ResourceNotFoundException("Campaign analytics", campaignId);
            }
        }

        List<CampaignHourlyStat> rows = statsMapper.findHourly(campaignId, range.start(), range.endExclusive());
        long impressions = 0;
        long clicks = 0;
        BigDecimal spend = BigDecimal.ZERO;
        for (CampaignHourlyStat row : rows) {
            impressions += row.getImpressions();
            clicks += row.getClicks();
            spend = spend.add(row.getSpend());
        }
        List<CampaignReportResponse.HourlyPoint> hourly = rows.stream()
                .map(r -> new CampaignReportResponse.HourlyPoint(r.getStatHour(),
                        Metrics.of(r.getImpressions(), r.getClicks(), r.getSpend())))
                .toList();

        log.debug("Campaign report built: campaignId={}, from={}, to={}, buckets={}", campaignId, range.from(), range.to(), rows.size());
        return new CampaignReportResponse(campaignId, range.from(), range.to(), Metrics.of(impressions, clicks, spend), hourly);
    }


    @Transactional(readOnly = true)
    public SummaryResponse summary(AuthenticatedUser user, Long requestedAdvertiserId, LocalDate from, LocalDate to) {
        DateRange range = DateRange.resolve(from, to, maxRangeDays);
        Long advertiserId = user.isAdmin() ? requestedAdvertiserId : user.id();

        List<CampaignTotals> totals = statsMapper.summarizeByCampaign(advertiserId, range.start(), range.endExclusive());
        long impressions = 0;
        long clicks = 0;
        BigDecimal spend = BigDecimal.ZERO;
        for (CampaignTotals t : totals) {
            impressions += t.getImpressions();
            clicks += t.getClicks();
            spend = spend.add(t.getSpend() == null ? BigDecimal.ZERO : t.getSpend());
        }
        List<SummaryResponse.CampaignLine> lines = totals.stream()
                .map(t -> new SummaryResponse.CampaignLine(t.getCampaignId(), Metrics.of(t.getImpressions(), t.getClicks(), t.getSpend())))
                .toList();
        return new SummaryResponse(advertiserId, range.from(), range.to(), Metrics.of(impressions, clicks, spend), lines);
    }
}
