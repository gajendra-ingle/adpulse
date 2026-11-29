package com.adpulse.campaign.dto;

import com.adpulse.campaign.domain.CampaignStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCampaignStatusRequest(
        @NotNull CampaignStatus status,
        @Size(max = 200) String reason) {
}
