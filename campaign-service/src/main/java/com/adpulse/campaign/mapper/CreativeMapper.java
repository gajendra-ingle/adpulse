package com.adpulse.campaign.mapper;

import com.adpulse.campaign.domain.Creative;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CreativeMapper {

    int insert(Creative creative);

    List<Creative> findByCampaignId(@Param("campaignId") Long campaignId);

    int countActiveByCampaignId(@Param("campaignId") Long campaignId);
}
