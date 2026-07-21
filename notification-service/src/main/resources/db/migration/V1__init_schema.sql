CREATE TABLE IF NOT EXISTS notification_logs (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    order_id UUID,
    channel VARCHAR(50) NOT NULL DEFAULT 'EMAIL',
    template VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'SENT',
    attempt_count INT NOT NULL DEFAULT 1,
    last_error TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_notification_user ON notification_logs(user_id);
CREATE INDEX IF NOT EXISTS idx_notification_order ON notification_logs(order_id);
