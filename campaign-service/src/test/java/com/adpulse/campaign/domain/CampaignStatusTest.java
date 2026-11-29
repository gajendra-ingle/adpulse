package com.adpulse.campaign.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CampaignStatusTest {

    @Test
    void draftCanOnlyBeActivatedOrCompleted() {
        assertThat(CampaignStatus.DRAFT.canTransitionTo(CampaignStatus.ACTIVE)).isTrue();
        assertThat(CampaignStatus.DRAFT.canTransitionTo(CampaignStatus.COMPLETED)).isTrue();
        assertThat(CampaignStatus.DRAFT.canTransitionTo(CampaignStatus.PAUSED)).isFalse();
    }

    @Test
    void activeAndPausedToggle() {
        assertThat(CampaignStatus.ACTIVE.canTransitionTo(CampaignStatus.PAUSED)).isTrue();
        assertThat(CampaignStatus.PAUSED.canTransitionTo(CampaignStatus.ACTIVE)).isTrue();
    }

    @Test
    void completedIsTerminal() {
        for (CampaignStatus target : CampaignStatus.values()) {
            assertThat(CampaignStatus.COMPLETED.canTransitionTo(target)).isFalse();
        }
    }

    @Test
    void onlyDraftAndPausedAreEditable() {
        assertThat(CampaignStatus.DRAFT.isEditable()).isTrue();
        assertThat(CampaignStatus.PAUSED.isEditable()).isTrue();
        assertThat(CampaignStatus.ACTIVE.isEditable()).isFalse();
        assertThat(CampaignStatus.EXHAUSTED.isEditable()).isFalse();
    }
}
