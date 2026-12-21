CREATE TABLE crawl_job
(
    id                  UUID        NOT NULL,
    scope_type          TEXT        NOT NULL,
    scope_category_id   TEXT,
    submitted_at        TIMESTAMPTZ NOT NULL,
    status              TEXT        NOT NULL,
    pending_tasks       INTEGER     NOT NULL,
    succeeded_tasks     INTEGER     NOT NULL,
    failed_tasks        INTEGER     NOT NULL,
    started_at          TIMESTAMPTZ,
    finished_at         TIMESTAMPTZ,
    version             BIGINT,
    retailer_id         TEXT        NOT NULL,
    base_url            TEXT        NOT NULL,
    discovery_strategy  TEXT        NOT NULL,
    fetch_strategy      TEXT        NOT NULL,
    extraction_strategy TEXT        NOT NULL,
    CONSTRAINT pk_crawl_job PRIMARY KEY (id)
);
