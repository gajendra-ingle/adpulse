package com.adpulse.campaign.service;

import com.adpulse.campaign.domain.Campaign;
import com.adpulse.campaign.mapper.CampaignMapper;
import com.adpulse.common.contract.ServableCampaign;
import com.adpulse.common.contract.ServableCreative;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ServableCampaignService {

    private final CampaignMapper campaignMapper;

    @Transactional(readOnly = true)
    public List<ServableCampaign> findServable() {
        List<Campaign> campaigns = campaignMapper.findServableCampaigns(LocalDate.now(ZoneOffset.UTC));
        log.debug("Servable campaigns requested: count={}", campaigns.size());
        return campaigns.stream().map(ServableCampaignService::toContract).toList();
    }

    private static ServableCampaign toContract(Campaign c) {
        List<ServableCreative> creatives = c.getCreatives().stream()
                .map(cr -> new ServableCreative(cr.getId(), cr.getTitle(), cr.getDescription(),
                        cr.getImageUrl(), cr.getLandingUrl(), cr.getSize()))
                .toList();
        return new ServableCampaign(c.getId(), c.getAdvertiserId(), c.getBidType(), c.getBidAmount(),
                c.getStartDate(), c.getEndDate(),
                List.copyOf(c.getTargetCountries()), List.copyOf(c.getTargetDevices()), List.copyOf(c.getTargetCategories()),
                creatives);
    }
}
