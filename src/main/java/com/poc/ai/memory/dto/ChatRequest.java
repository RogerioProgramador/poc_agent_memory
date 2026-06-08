package com.poc.ai.memory.dto;

import java.util.UUID;

import lombok.Data;

@Data
public class ChatRequest {
    private UUID conversationId;
    private String message;
}
