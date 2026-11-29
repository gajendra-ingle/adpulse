package com.adpulse.campaign.domain;


public enum CampaignStatus {
    DRAFT,
    ACTIVE,
    PAUSED,
    EXHAUSTED,
    COMPLETED;

    public boolean canTransitionTo(CampaignStatus target) {
        return switch (this) {
            case DRAFT -> target == ACTIVE || target == COMPLETED;
            case ACTIVE -> target == PAUSED || target == COMPLETED || target == EXHAUSTED;
            case PAUSED -> target == ACTIVE || target == COMPLETED;
            case EXHAUSTED -> target == COMPLETED;
            case COMPLETED -> false;
        };
    }

    public boolean isEditable() {
        return this == DRAFT || this == PAUSED;
    }

    public boolean acceptsNewCreatives() {
        return this != COMPLETED && this != EXHAUSTED;
    }
}
