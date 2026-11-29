package com.adpulse.campaign.dto;

import com.adpulse.common.event.BidType;
import com.adpulse.common.event.DeviceType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public record UpdateCampaignRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull BidType bidType,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 4) BigDecimal bidAmount,
        @NotNull @DecimalMin(value = "1.00") @Digits(integer = 12, fraction = 2) BigDecimal totalBudget,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate,
        @Size(max = 50) List<@Pattern(regexp = "^[A-Za-z]{2}$", message = "must be an ISO-3166 alpha-2 country code") String> targetCountries,
        @Size(max = 3) List<@NotNull DeviceType> targetDevices,
        @Size(max = 20) List<@NotBlank @Size(max = 50) String> targetCategories,
        @NotNull @Min(0) Integer version) {
}
