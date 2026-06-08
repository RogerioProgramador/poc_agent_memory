
CREATE TABLE semantic_memory (
    id         UUID PRIMARY KEY,
    user_id    VARCHAR(100),
    statement  TEXT,
    embedding  VECTOR(768),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
