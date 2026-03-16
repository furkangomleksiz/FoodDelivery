CREATE TABLE event_dedupe (
    event_id UUID PRIMARY KEY,
    event_type VARCHAR(255) NOT NULL,
    processed_at TIMESTAMP NOT NULL
);

CREATE TABLE notification_logs (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    type VARCHAR(100) NOT NULL,
    recipient VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    sent_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_notification_logs_event_id ON notification_logs(event_id);
