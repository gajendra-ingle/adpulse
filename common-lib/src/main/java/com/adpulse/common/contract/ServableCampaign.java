package com.adpulse.common.contract;

import com.adpulse.common.event.BidType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public record ServableCampaign(
        Long id,
        Long advertiserId,
        BidType bidType,
        BigDecimal bidAmount,
        LocalDate startDate,
        LocalDate endDate,
        List<String> targetCountries,
        List<String> targetDevices,
        List<String> targetCategories,
        List<ServableCreative> creatives) {
}
