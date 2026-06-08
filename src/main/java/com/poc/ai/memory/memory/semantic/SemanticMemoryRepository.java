package com.poc.ai.memory.memory.semantic;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface SemanticMemoryRepository extends JpaRepository<SemanticMemory, UUID> {

    @Query(value = """
            SELECT statement
            FROM semantic_memory
            WHERE user_id = :userId
            ORDER BY embedding <-> CAST(:embedding AS vector)
            LIMIT 5
            """, nativeQuery = true)
    List<Object[]> findRelevant(
            @Param("userId") String userId,
            @Param("embedding") float[] embedding
    );
}
