package com.adpulse.campaign.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class Creative {
    private Long id;
    private Long campaignId;
    private String name;
    private String title;
    private String description;
    private String imageUrl;
    private String landingUrl;
    private String size;
    private CreativeStatus status;
    private OffsetDateTime createdAt;
}
