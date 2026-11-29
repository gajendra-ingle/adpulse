package com.adpulse.campaign.service;

import com.adpulse.campaign.domain.Campaign;
import com.adpulse.campaign.domain.CampaignStatus;
import com.adpulse.campaign.domain.Creative;
import com.adpulse.campaign.domain.CreativeStatus;
import com.adpulse.campaign.dto.CreateCreativeRequest;
import com.adpulse.campaign.dto.CreativeResponse;
import com.adpulse.campaign.mapper.CreativeMapper;
import com.adpulse.common.exception.BusinessRuleException;
import com.adpulse.common.exception.ErrorCode;
import com.adpulse.common.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreativeService {

    private final CampaignService campaignService;
    private final CreativeMapper creativeMapper;
    private final CampaignEventPublisher eventPublisher;

    @Transactional
    public CreativeResponse addCreative(AuthenticatedUser user, Long campaignId, CreateCreativeRequest request) {
        Campaign campaign = campaignService.loadOwned(user, campaignId);
        if (!campaign.getStatus().acceptsNewCreatives()) {
            throw new BusinessRuleException(ErrorCode.INVALID_STATE_TRANSITION,
                    "Creatives cannot be added to a " + campaign.getStatus() + " campaign");
        }

        Creative creative = new Creative();
        creative.setCampaignId(campaignId);
        creative.setName(request.name().trim());
        creative.setTitle(request.title().trim());
        creative.setDescription(request.description());
        creative.setImageUrl(request.imageUrl());
        creative.setLandingUrl(request.landingUrl());
        creative.setSize(request.size().toLowerCase(Locale.ROOT));
        creative.setStatus(CreativeStatus.ACTIVE);
        creative.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        creativeMapper.insert(creative);

        if (campaign.getStatus() == CampaignStatus.ACTIVE) {
            eventPublisher.statusChanged(campaignId, campaign.getAdvertiserId(),
                    CampaignStatus.ACTIVE.name(), CampaignStatus.ACTIVE.name(), "Creative " + creative.getId() + " added");
        }

        log.info("Creative added: creativeId={}, campaignId={}, size={}", creative.getId(), campaignId, creative.getSize());
        return CreativeResponse.from(creative);
    }

    @Transactional(readOnly = true)
    public List<CreativeResponse> list(AuthenticatedUser user, Long campaignId) {
        campaignService.loadOwned(user, campaignId);
        return creativeMapper.findByCampaignId(campaignId).stream().map(CreativeResponse::from).toList();
    }
}
