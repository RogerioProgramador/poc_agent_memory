package com.poc.ai.memory.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatResponse {
    private UUID conversationId;
    private String response;
}
