package com.poc.ai.memory.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.poc.ai.memory.dto.MessageDto;
import com.poc.ai.memory.chat.Conversation;
import com.poc.ai.memory.chat.ConversationService;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ConversationController {
    
    private final ConversationService conversationService;

    @GetMapping("/conversations")
    public List<Conversation> getConversations() {
        String userId = "john.doe";
        return conversationService.getConversations(userId);
    }

    @GetMapping("/conversations/{conversationId}/messages")
    public List<MessageDto> getMessages(@PathVariable UUID conversationId) {
        return conversationService.getMessages(conversationId);
    }
    
}
