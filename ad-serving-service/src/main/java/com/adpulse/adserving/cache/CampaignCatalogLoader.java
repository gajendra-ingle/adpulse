package com.adpulse.adserving.cache;

import com.adpulse.adserving.client.CampaignClient;
import com.adpulse.common.contract.ServableCampaign;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
@RequiredArgsConstructor
public class CampaignCatalogLoader {

    private final CampaignClient campaignClient;

    @Retry(name = "campaignService")
    @CircuitBreaker(name = "campaignService")
    public List<ServableCampaign> load() {
        return campaignClient.getServableCampaigns();
    }
}
