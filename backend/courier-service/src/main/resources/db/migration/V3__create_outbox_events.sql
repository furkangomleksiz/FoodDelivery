CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    event_type VARCHAR(255) NOT NULL,
    routing_key VARCHAR(255),
    payload TEXT NOT NULL,
    correlation_id VARCHAR(255) NOT NULL,
    published BOOLEAN NOT NULL DEFAULT false,
    scheduled_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    published_at TIMESTAMP
);

CREATE INDEX idx_outbox_events_unpublished ON outbox_events(scheduled_at)
    WHERE published = false;
