package com.poc.ai.memory.memory.episodic;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ConversationSummaryRepository extends JpaRepository<ConversationSummary, UUID> {

    @Query(value = """
        SELECT conversation_id, user_id, summary
        FROM conversation_summary
        WHERE user_id = :userId
        ORDER BY embedding <-> CAST(:embedding AS vector)
        LIMIT 3
        """, nativeQuery = true)
    List<Object[]> findTopSimilar(
            @Param("userId") String userId,
            @Param("embedding") float[] embedding
    );
}
