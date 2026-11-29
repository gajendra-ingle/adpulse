package com.adpulse.campaign.mapper;

import com.adpulse.campaign.domain.Campaign;
import com.adpulse.campaign.domain.CampaignSearchCriteria;
import com.adpulse.campaign.domain.CampaignStatus;
import com.adpulse.campaign.domain.SpendResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface CampaignMapper {

    int insert(Campaign campaign);

    Optional<Campaign> findById(@Param("id") Long id);

    List<Campaign> search(CampaignSearchCriteria criteria);

    long count(CampaignSearchCriteria criteria);

    int update(Campaign campaign);

    int updateStatus(@Param("id") Long id,
                     @Param("expectedStatus") CampaignStatus expectedStatus,
                     @Param("newStatus") CampaignStatus newStatus,
                     @Param("version") int version);

    SpendResult addSpend(@Param("id") Long id, @Param("cost") BigDecimal cost);

    List<Campaign> findServableCampaigns(@Param("today") LocalDate today);
}
