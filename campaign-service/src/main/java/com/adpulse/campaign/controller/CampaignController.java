package com.adpulse.campaign.controller;

import com.adpulse.campaign.domain.CampaignStatus;
import com.adpulse.campaign.dto.CampaignResponse;
import com.adpulse.campaign.dto.CreateCampaignRequest;
import com.adpulse.campaign.dto.CreateCreativeRequest;
import com.adpulse.campaign.dto.CreativeResponse;
import com.adpulse.campaign.dto.UpdateCampaignRequest;
import com.adpulse.campaign.dto.UpdateCampaignStatusRequest;
import com.adpulse.campaign.service.CampaignService;
import com.adpulse.campaign.service.CreativeService;
import com.adpulse.common.dto.PageResponse;
import com.adpulse.common.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Campaigns")
@RestController
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADVERTISER','ADMIN')")
public class CampaignController {

    private final CampaignService campaignService;
    private final CreativeService creativeService;

    @Operation(summary = "Create a campaign (starts as DRAFT)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADVERTISER')")
    public CampaignResponse create(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody CreateCampaignRequest request) {
        return campaignService.create(user, request);
    }

    @Operation(summary = "Search own campaigns (admins see all)")
    @GetMapping
    public PageResponse<CampaignResponse> search(@AuthenticationPrincipal AuthenticatedUser user,
                                                 @RequestParam(required = false) CampaignStatus status,
                                                 @RequestParam(required = false) @Size(max = 150) String name,
                                                 @RequestParam(defaultValue = "0") @Min(0) int page,
                                                 @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return campaignService.search(user, status, name, page, size);
    }

    @Operation(summary = "Get one campaign")
    @GetMapping("/{id}")
    public CampaignResponse get(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable @Positive Long id) {
        return campaignService.get(user, id);
    }

    @Operation(summary = "Replace a DRAFT or PAUSED campaign (optimistic locking via version)")
    @PutMapping("/{id}")
    public CampaignResponse update(@AuthenticationPrincipal AuthenticatedUser user,
                                   @PathVariable @Positive Long id,
                                   @Valid @RequestBody UpdateCampaignRequest request) {
        return campaignService.update(user, id, request);
    }

    @Operation(summary = "Activate, pause or complete a campaign")
    @PatchMapping("/{id}/status")
    public CampaignResponse changeStatus(@AuthenticationPrincipal AuthenticatedUser user,
                                         @PathVariable @Positive Long id,
                                         @Valid @RequestBody UpdateCampaignStatusRequest request) {
        return campaignService.changeStatus(user, id, request);
    }

    @Operation(summary = "Add a creative (ad) to a campaign")
    @PostMapping("/{id}/creatives")
    @ResponseStatus(HttpStatus.CREATED)
    public CreativeResponse addCreative(@AuthenticationPrincipal AuthenticatedUser user,
                                        @PathVariable @Positive Long id,
                                        @Valid @RequestBody CreateCreativeRequest request) {
        return creativeService.addCreative(user, id, request);
    }

    @Operation(summary = "List a campaign's creatives")
    @GetMapping("/{id}/creatives")
    public List<CreativeResponse> listCreatives(@AuthenticationPrincipal AuthenticatedUser user,
                                                @PathVariable @Positive Long id) {
        return creativeService.list(user, id);
    }
}
