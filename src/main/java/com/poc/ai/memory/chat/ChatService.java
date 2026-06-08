package com.poc.ai.memory.chat;

import com.poc.ai.memory.dto.ChatRequest;
import com.poc.ai.memory.dto.ChatResponse;
import com.poc.ai.memory.event.ChatCompletedEvent;
import com.poc.ai.memory.memory.persona.PersonaAdvisor;
import com.poc.ai.memory.memory.episodic.SummaryAdvisor;
import com.poc.ai.memory.memory.semantic.SemanticFactAdvisor;
import com.poc.ai.memory.memory.pipeline.FinalPromptAdvisor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;
    private final ConversationService conversationService;
    private final ChatMessageRepository chatMessageRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final PersonaAdvisor personaAdvisor;
    private final SummaryAdvisor summaryAdvisor;
    private final SemanticFactAdvisor semanticFactAdvisor;
    private final FinalPromptAdvisor finalPromptAdvisor;

    public ChatResponse getResponse(ChatRequest chatRequest) {

        UUID conversationId = chatRequest.getConversationId();
        String userId = "john.doe";

        if (conversationId == null) {
            conversationId = conversationService.createConversation(userId);
        }

        saveChatMessage(conversationId, "USER", chatRequest.getMessage());

        List<ChatMessage> messages = fetchRecentMessages(conversationId);

        List<Message> promptMessages = new ArrayList<>();
        for (ChatMessage msg : messages) {
            if ("USER".equals(msg.getRole())) {
                promptMessages.add(new UserMessage(msg.getContent()));
            } else {
                promptMessages.add(new AssistantMessage(msg.getContent()));
            }
        }

        Prompt inputPrompt = new Prompt(promptMessages);

        String aiResponse = chatClient.prompt(inputPrompt)
                .advisors(advisor -> advisor.param("userId", userId))
                .advisors(personaAdvisor, summaryAdvisor, semanticFactAdvisor, finalPromptAdvisor)
                .call()
                .content();

        saveChatMessage(conversationId, "ASSISTANT", aiResponse);

        eventPublisher.publishEvent(new ChatCompletedEvent(conversationId, userId));

        return new ChatResponse(conversationId, aiResponse);
    }

    private List<ChatMessage> fetchRecentMessages(UUID conversationId) {
        List<ChatMessage> allMessages = chatMessageRepository
                .findByConversationIdOrderByCreatedAtAsc(conversationId);

        return allMessages.stream()
                .skip(Math.max(0, allMessages.size() - 4))
                .toList();
    }

    private void saveChatMessage(UUID conversationId, String role, String content) {
        ChatMessage msg = new ChatMessage();
        msg.setId(UUID.randomUUID());
        msg.setConversationId(conversationId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setCreatedAt(LocalDateTime.now());
        chatMessageRepository.save(msg);
    }
}
