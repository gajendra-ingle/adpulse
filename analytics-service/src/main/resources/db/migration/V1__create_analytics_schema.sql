CREATE TABLE campaign_hourly_stats (
    campaign_id   BIGINT         NOT NULL,
    stat_hour     TIMESTAMPTZ    NOT NULL,
    advertiser_id BIGINT         NOT NULL,
    impressions   BIGINT         NOT NULL DEFAULT 0,
    clicks        BIGINT         NOT NULL DEFAULT 0,
    spend         NUMERIC(18, 6) NOT NULL DEFAULT 0,
    updated_at    TIMESTAMPTZ    NOT NULL DEFAULT now(),
    PRIMARY KEY (campaign_id, stat_hour)
);

CREATE INDEX ix_hourly_stats_advertiser ON campaign_hourly_stats (advertiser_id, stat_hour);

-- Idempotent consumer
CREATE TABLE processed_events (
    event_id     UUID        PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_processed_events_at ON processed_events (processed_at);
