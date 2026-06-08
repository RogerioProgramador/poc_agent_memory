package com.poc.ai.memory.memory.semantic;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SemanticMemoryService {

    private final EmbeddingModel embeddingModel;
    private final SemanticMemoryRepository repo;

    public List<String> findRelevantFacts(String userId, float[] queryEmbedding) {
        List<Object[]> rows = repo.findRelevant(userId, queryEmbedding);
        return rows.stream().map(r -> r[0].toString()).toList();
    }

    public void save(String userId, List<String> statements) {
        for (String stmt : statements) {
            float[] embedding = embeddingModel.embed(stmt);

            SemanticMemory entity = SemanticMemory.builder()
                    .id(UUID.randomUUID())
                    .userId(userId)
                    .statement(stmt)
                    .embedding(embedding)
                    .createdAt(LocalDateTime.now())
                    .build();

            repo.save(entity);
        }
    }
}
