package com.poc.ai.memory.chat;

import com.poc.ai.memory.dto.MessageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository repository;
    private final ChatMessageRepository chatMessageRepository;

    public List<Conversation> getConversations(String userId) {
        return repository.findByUserIdOrderByCreatedAtAsc(userId);
    }

    public List<MessageDto> getMessages(UUID conversationId) {
        return chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)
                .stream()
                .map(m -> new MessageDto(m.getRole(), m.getContent()))
                .toList();
    }

    public UUID createConversation(String userId) {
        Conversation conversation = new Conversation(UUID.randomUUID(), userId, LocalDateTime.now());
        repository.save(conversation);
        return conversation.getId();
    }
}
