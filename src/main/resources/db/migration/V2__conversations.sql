CREATE TABLE conversations (
       id UUID PRIMARY KEY,
       user_id VARCHAR(100),
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE chat_messages (
       id UUID PRIMARY KEY,
       conversation_id UUID,
       role VARCHAR(20),
       content TEXT,
       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);