package com.poc.ai.memory.event;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@AllArgsConstructor
@Data
public class ChatCompletedEvent {
    private final UUID conversationId;
    private final String userId;
}
