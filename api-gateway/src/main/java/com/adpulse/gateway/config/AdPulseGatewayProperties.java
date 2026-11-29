package com.adpulse.gateway.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties(prefix = "adpulse.gateway")
public record AdPulseGatewayProperties(Jwt jwt, List<String> publicPaths) {

    public AdPulseGatewayProperties {
        publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
    }

    public record Jwt(@NotBlank String secret, @NotBlank String issuer) {
    }
}
