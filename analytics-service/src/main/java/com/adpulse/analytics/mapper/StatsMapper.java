package com.adpulse.analytics.mapper;

import com.adpulse.analytics.domain.CampaignHourlyStat;
import com.adpulse.analytics.domain.CampaignTotals;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.OffsetDateTime;
import java.util.List;

@Mapper
public interface StatsMapper {

    int upsertHourly(CampaignHourlyStat delta);

    List<CampaignHourlyStat> findHourly(@Param("campaignId") Long campaignId,
                                        @Param("from") OffsetDateTime from,
                                        @Param("to") OffsetDateTime to);

    Long findCampaignOwner(@Param("campaignId") Long campaignId);

    List<CampaignTotals> summarizeByCampaign(@Param("advertiserId") Long advertiserId,
                                             @Param("from") OffsetDateTime from,
                                             @Param("to") OffsetDateTime to);
}
