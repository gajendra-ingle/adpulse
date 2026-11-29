package com.adpulse.adserving.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "adpulse.ad-serving")
public record AdServingProperties(
        @NotBlank String trackingBaseUrl,
        @NotBlank String trackingTokenSecret,
        @NotNull Duration trackingTokenTtl,
        @DecimalMin("0.0001") @DecimalMax("1.0") double defaultCtr) {

    @Override
    public String toString() {
        return "AdServingProperties[trackingBaseUrl=" + trackingBaseUrl + ", trackingTokenSecret=****, trackingTokenTtl="
                + trackingTokenTtl + ", defaultCtr=" + defaultCtr + "]";
    }
}
