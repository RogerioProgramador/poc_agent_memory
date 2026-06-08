package com.poc.ai.memory.memory.episodic;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EpisodicMemoryService {

    private final EmbeddingModel embeddingModel;
    private final ConversationSummaryRepository repo;
    private final JdbcTemplate jdbcTemplate;

    public List<ConversationSummary> findSimilar(String userId, float[] queryEmbedding) {
        List<Object[]> rows = repo.findTopSimilar(userId, queryEmbedding);

        return rows.stream().map(r -> {
            ConversationSummary cs = new ConversationSummary();
            cs.setConversationId(UUID.fromString(r[0].toString()));
            cs.setUserId((String) r[1]);
            cs.setSummary((String) r[2]);
            return cs;
        }).toList();
    }

    public void save(UUID conversationId, String userId, String summary) {
        float[] embedding = embeddingModel.embed(summary);

        jdbcTemplate.update("""
            DELETE FROM conversation_summary WHERE conversation_id = ?
            """, conversationId);

        ConversationSummary entity = ConversationSummary.builder()
                .conversationId(conversationId)
                .userId(userId)
                .summary(summary)
                .embedding(embedding)
                .createdAt(LocalDateTime.now())
                .build();

        repo.save(entity);
    }
}
