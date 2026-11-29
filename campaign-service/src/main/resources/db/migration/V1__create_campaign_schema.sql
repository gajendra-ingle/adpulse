CREATE TABLE campaigns (
    id                BIGSERIAL PRIMARY KEY,
    advertiser_id     BIGINT        NOT NULL,
    name              VARCHAR(150)  NOT NULL,
    status            VARCHAR(20)   NOT NULL CHECK (status IN ('DRAFT', 'ACTIVE', 'PAUSED', 'EXHAUSTED', 'COMPLETED')),
    bid_type          VARCHAR(10)   NOT NULL CHECK (bid_type IN ('CPM', 'CPC')),
    bid_amount        NUMERIC(12, 4) NOT NULL CHECK (bid_amount > 0),
    total_budget      NUMERIC(18, 6) NOT NULL CHECK (total_budget > 0),
    spent_amount      NUMERIC(18, 6) NOT NULL DEFAULT 0 CHECK (spent_amount >= 0),
    start_date        DATE          NOT NULL,
    end_date          DATE          NOT NULL,
    target_countries  TEXT[]        NOT NULL DEFAULT '{}',
    target_devices    TEXT[]        NOT NULL DEFAULT '{}',
    target_categories TEXT[]        NOT NULL DEFAULT '{}',
    version           INT           NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at        TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_campaign_dates CHECK (end_date >= start_date)
);

CREATE INDEX ix_campaigns_advertiser ON campaigns (advertiser_id, created_at DESC);
CREATE INDEX ix_campaigns_active ON campaigns (start_date, end_date) WHERE status = 'ACTIVE';
CREATE UNIQUE INDEX ux_campaigns_advertiser_name ON campaigns (advertiser_id, LOWER(name));

CREATE TABLE creatives (
    id          BIGSERIAL PRIMARY KEY,
    campaign_id BIGINT        NOT NULL REFERENCES campaigns (id) ON DELETE CASCADE,
    name        VARCHAR(150)  NOT NULL,
    title       VARCHAR(100)  NOT NULL,
    description VARCHAR(300),
    image_url   VARCHAR(1000) NOT NULL,
    landing_url VARCHAR(1000) NOT NULL,
    size        VARCHAR(20)   NOT NULL,
    status      VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX ix_creatives_campaign ON creatives (campaign_id);

CREATE TABLE outbox_events (
    id             UUID         PRIMARY KEY,
    aggregate_type VARCHAR(50)  NOT NULL,
    aggregate_id   VARCHAR(50)  NOT NULL,
    event_type     VARCHAR(50)  NOT NULL,
    topic          VARCHAR(150) NOT NULL,
    payload        JSONB        NOT NULL,
    attempts       INT          NOT NULL DEFAULT 0,
    last_error     VARCHAR(500),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at   TIMESTAMPTZ
);

CREATE INDEX ix_outbox_pending ON outbox_events (created_at) WHERE published_at IS NULL;

CREATE TABLE processed_events (
    event_id     UUID        PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX ix_processed_events_at ON processed_events (processed_at);
