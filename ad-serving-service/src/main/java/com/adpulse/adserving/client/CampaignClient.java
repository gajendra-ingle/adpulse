package com.adpulse.adserving.client;

import com.adpulse.common.contract.ServableCampaign;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "campaign-service", path = "/internal/v1/campaigns")
public interface CampaignClient {

    @GetMapping("/servable")
    List<ServableCampaign> getServableCampaigns();
}
