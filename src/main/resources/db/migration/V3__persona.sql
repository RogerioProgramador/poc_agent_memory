
CREATE TABLE user_persona (
    user_id    VARCHAR(100),
    key        VARCHAR(100),
    value      TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, key)
);
