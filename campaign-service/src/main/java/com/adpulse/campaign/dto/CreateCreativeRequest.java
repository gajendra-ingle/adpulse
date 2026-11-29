package com.adpulse.campaign.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCreativeRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 100) String title,
        @Size(max = 300) String description,
        @NotBlank @Size(max = 1000) @Pattern(regexp = "^https?://\\S+$", message = "must be an http(s) URL") String imageUrl,
        @NotBlank @Size(max = 1000) @Pattern(regexp = "^https?://\\S+$", message = "must be an http(s) URL") String landingUrl,
        @NotBlank @Pattern(regexp = "^\\d{2,4}x\\d{2,4}$", message = "must look like 300x250") String size) {
}
