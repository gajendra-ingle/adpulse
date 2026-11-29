package com.adpulse.campaign.controller;

import com.adpulse.campaign.service.ServableCampaignService;
import com.adpulse.common.contract.ServableCampaign;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Hidden
@RestController
@RequestMapping("/internal/v1/campaigns")
@RequiredArgsConstructor
public class InternalCampaignController {

    private final ServableCampaignService servableCampaignService;

    @GetMapping("/servable")
    public List<ServableCampaign> servable() {
        return servableCampaignService.findServable();
    }
}
