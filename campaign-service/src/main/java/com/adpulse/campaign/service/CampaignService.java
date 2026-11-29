package com.adpulse.campaign.service;

import com.adpulse.campaign.domain.Campaign;
import com.adpulse.campaign.domain.CampaignSearchCriteria;
import com.adpulse.campaign.domain.CampaignStatus;
import com.adpulse.campaign.dto.CampaignResponse;
import com.adpulse.campaign.dto.CreateCampaignRequest;
import com.adpulse.campaign.dto.UpdateCampaignRequest;
import com.adpulse.campaign.dto.UpdateCampaignStatusRequest;
import com.adpulse.campaign.mapper.CampaignMapper;
import com.adpulse.campaign.mapper.CreativeMapper;
import com.adpulse.common.dto.PageResponse;
import com.adpulse.common.event.DeviceType;
import com.adpulse.common.exception.BusinessRuleException;
import com.adpulse.common.exception.ConflictException;
import com.adpulse.common.exception.ErrorCode;
import com.adpulse.common.exception.ResourceNotFoundException;
import com.adpulse.common.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CampaignService {

    private final CampaignMapper campaignMapper;
    private final CreativeMapper creativeMapper;
    private final CampaignEventPublisher eventPublisher;

    @Transactional
    public CampaignResponse create(AuthenticatedUser user, CreateCampaignRequest request) {
        validateDates(request.startDate(), request.endDate());

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        Campaign campaign = new Campaign();
        campaign.setAdvertiserId(user.id());
        campaign.setName(request.name().trim());
        campaign.setStatus(CampaignStatus.DRAFT);
        campaign.setBidType(request.bidType());
        campaign.setBidAmount(request.bidAmount());
        campaign.setTotalBudget(request.totalBudget());
        campaign.setSpentAmount(BigDecimal.ZERO);
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        campaign.setTargetCountries(normalize(request.targetCountries(), true));
        campaign.setTargetDevices(deviceNames(request.targetDevices()));
        campaign.setTargetCategories(normalize(request.targetCategories(), false));
        campaign.setVersion(0);
        campaign.setCreatedAt(now);
        campaign.setUpdatedAt(now);

        try {
            campaignMapper.insert(campaign);
        } catch (DuplicateKeyException ex) {
            throw new ConflictException(ErrorCode.DUPLICATE_RESOURCE,
                    "You already have a campaign named '" + campaign.getName() + "'");
        }

        log.info("Campaign created: campaignId={}, advertiserId={}, bidType={}, bid={}, budget={}",
                campaign.getId(), user.id(), campaign.getBidType(), campaign.getBidAmount(), campaign.getTotalBudget());
        return CampaignResponse.from(campaign);
    }

    @Transactional(readOnly = true)
    public CampaignResponse get(AuthenticatedUser user, Long id) {
        return CampaignResponse.from(loadOwned(user, id));
    }

    @Transactional(readOnly = true)
    public PageResponse<CampaignResponse> search(AuthenticatedUser user, CampaignStatus status, String name, int page, int size) {
        CampaignSearchCriteria criteria = CampaignSearchCriteria.builder()
                .advertiserId(user.isAdmin() ? null : user.id())
                .status(status)
                .nameContains(name == null ? null : name.trim())
                .limit(size)
                .offset((long) page * size)
                .build();
        List<CampaignResponse> content = campaignMapper.search(criteria).stream().map(CampaignResponse::from).toList();
        return PageResponse.of(content, page, size, campaignMapper.count(criteria));
    }

    @Transactional
    public CampaignResponse update(AuthenticatedUser user, Long id, UpdateCampaignRequest request) {
        Campaign campaign = loadOwned(user, id);
        if (!campaign.getStatus().isEditable()) {
            throw new BusinessRuleException(ErrorCode.INVALID_STATE_TRANSITION,
                    "Campaign can only be edited while DRAFT or PAUSED (current: " + campaign.getStatus() + ")");
        }
        if (campaign.getVersion() != request.version()) {
            throw staleVersion(id);
        }
        validateDates(request.startDate(), request.endDate());
        if (request.totalBudget().compareTo(campaign.getSpentAmount()) <= 0) {
            throw new BusinessRuleException("Total budget must be greater than the amount already spent ("
                    + campaign.getSpentAmount().toPlainString() + ")");
        }

        campaign.setName(request.name().trim());
        campaign.setBidType(request.bidType());
        campaign.setBidAmount(request.bidAmount());
        campaign.setTotalBudget(request.totalBudget());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        campaign.setTargetCountries(normalize(request.targetCountries(), true));
        campaign.setTargetDevices(deviceNames(request.targetDevices()));
        campaign.setTargetCategories(normalize(request.targetCategories(), false));

        int updated;
        try {
            updated = campaignMapper.update(campaign);
        } catch (DuplicateKeyException ex) {
            throw new ConflictException(ErrorCode.DUPLICATE_RESOURCE,
                    "You already have a campaign named '" + campaign.getName() + "'");
        }
        if (updated == 0) {
            throw staleVersion(id);
        }

        log.info("Campaign updated: campaignId={}, by userId={}, newVersion={}", id, user.id(), campaign.getVersion() + 1);
        return CampaignResponse.from(campaignMapper.findById(id).orElseThrow(() -> new ResourceNotFoundException("Campaign", id)));
    }

    @Transactional
    public CampaignResponse changeStatus(AuthenticatedUser user, Long id, UpdateCampaignStatusRequest request) {
        Campaign campaign = loadOwned(user, id);
        CampaignStatus current = campaign.getStatus();
        CampaignStatus target = request.status();

        if (target == CampaignStatus.EXHAUSTED) {
            throw new BusinessRuleException(ErrorCode.INVALID_STATE_TRANSITION, "EXHAUSTED is set automatically when the budget runs out");
        }
        if (current == target) {
            return CampaignResponse.from(campaign);   // idempotent
        }
        if (!current.canTransitionTo(target)) {
            throw new BusinessRuleException(ErrorCode.INVALID_STATE_TRANSITION,
                    "Cannot change campaign status from " + current + " to " + target);
        }
        if (target == CampaignStatus.ACTIVE) {
            assertCanActivate(campaign);
        }

        int updated = campaignMapper.updateStatus(id, current, target, campaign.getVersion());
        if (updated == 0) {
            throw staleVersion(id);
        }
        eventPublisher.statusChanged(id, campaign.getAdvertiserId(), current.name(), target.name(),
                request.reason() == null ? "Changed by user " + user.id() : request.reason());

        log.info("Campaign status changed: campaignId={}, {} -> {}, by userId={}", id, current, target, user.id());
        return CampaignResponse.from(campaignMapper.findById(id).orElseThrow(() -> new ResourceNotFoundException("Campaign", id)));
    }

    /**
     * Ownership check. Another advertiser's campaign gets a 404 (not a 403), so ids cannot be probed.
     */
    public Campaign loadOwned(AuthenticatedUser user, Long id) {
        Campaign campaign = campaignMapper.findById(id).orElseThrow(() -> new ResourceNotFoundException("Campaign", id));
        if (!user.isAdmin() && !Objects.equals(campaign.getAdvertiserId(), user.id())) {
            log.warn("SECURITY: userId={} tried to access campaignId={} owned by advertiserId={}",
                    user.id(), id, campaign.getAdvertiserId());
            throw new ResourceNotFoundException("Campaign", id);
        }
        return campaign;
    }

    private void assertCanActivate(Campaign campaign) {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        if (campaign.getEndDate().isBefore(today)) {
            throw new BusinessRuleException("Campaign end date " + campaign.getEndDate() + " is in the past");
        }
        if (campaign.getSpentAmount().compareTo(campaign.getTotalBudget()) >= 0) {
            throw new BusinessRuleException("Campaign has no remaining budget");
        }
        if (creativeMapper.countActiveByCampaignId(campaign.getId()) == 0) {
            throw new BusinessRuleException("Add at least one active creative before activating the campaign");
        }
    }

    private static void validateDates(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new BusinessRuleException("endDate must be on or after startDate");
        }
        if (end.isBefore(LocalDate.now(ZoneOffset.UTC))) {
            throw new BusinessRuleException("endDate cannot be in the past");
        }
    }

    private static ConflictException staleVersion(Long id) {
        return new ConflictException(ErrorCode.CONCURRENT_MODIFICATION,
                "Campaign " + id + " was modified by someone else. Reload it and try again.");
    }

    private static List<String> normalize(List<String> values, boolean upperCase) {
        if (values == null) {
            return new ArrayList<>();
        }
        return values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(s -> upperCase ? s.toUpperCase(Locale.ROOT) : s.toLowerCase(Locale.ROOT))
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static List<String> deviceNames(List<DeviceType> devices) {
        if (devices == null) {
            return new ArrayList<>();
        }
        return devices.stream().filter(Objects::nonNull).map(Enum::name).distinct()
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
