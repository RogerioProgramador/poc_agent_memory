package com.poc.ai.memory.memory;

import com.poc.ai.memory.chat.ChatMessage;
import com.poc.ai.memory.chat.ChatMessageRepository;
import com.poc.ai.memory.event.ChatCompletedEvent;
import com.poc.ai.memory.memory.episodic.EpisodicMemoryService;
import com.poc.ai.memory.memory.episodic.SummaryExtractionService;
import com.poc.ai.memory.memory.persona.PersonaExtractionService;
import com.poc.ai.memory.memory.persona.PersonaService;
import com.poc.ai.memory.memory.semantic.SemanticExtractionService;
import com.poc.ai.memory.memory.semantic.SemanticMemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class MemoryWorker {

    private final ChatMessageRepository chatMessageRepository;

    private final PersonaExtractionService personaExtractionService;
    private final PersonaService personaService;

    private final SummaryExtractionService summaryExtractionService;
    private final EpisodicMemoryService episodicMemoryService;

    private final SemanticExtractionService semanticExtractionService;
    private final SemanticMemoryService semanticMemoryService;

    @Async
    @EventListener
    public void handle(ChatCompletedEvent event) {
        UUID conversationId = event.getConversationId();
        String userId = event.getUserId();

        List<ChatMessage> allMessages =
                chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);

        if (!allMessages.isEmpty()) {
            List<ChatMessage> userMessages = allMessages.stream()
                    .filter(m -> "USER".equals(m.getRole()))
                    .toList();

            Map<String, String> personaData = personaExtractionService.extract(userMessages);
            personaService.save(userId, personaData);

            String conversationSummary = summaryExtractionService.summarize(allMessages);
            episodicMemoryService.save(conversationId, userId, conversationSummary);

            List<String> facts = semanticExtractionService.extractFacts(userMessages);
            semanticMemoryService.save(userId, facts);
        }
    }
}
