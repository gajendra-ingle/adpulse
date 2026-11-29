package com.adpulse.auth.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "adpulse.auth")
public record AuthProperties(
        @NotNull Duration refreshTokenTtl,
        String adminEmail,
        String adminPassword) {

    @Override
    public String toString() {
        return "AuthProperties[refreshTokenTtl=" + refreshTokenTtl + ", adminEmail=" + adminEmail + ", adminPassword=****]";
    }
}
