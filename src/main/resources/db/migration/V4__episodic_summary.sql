
CREATE TABLE conversation_summary (
    conversation_id UUID PRIMARY KEY,
    user_id         VARCHAR(100),
    summary         TEXT,
    embedding       VECTOR(768),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
