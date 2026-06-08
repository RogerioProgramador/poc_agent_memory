package com.poc.ai.memory.memory.semantic;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "semantic_memory")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SemanticMemory {

    @Id
    private UUID id;

    private String userId;

    @Column(columnDefinition = "TEXT")
    private String statement;

    @Column(columnDefinition = "vector(768)")
    private float[] embedding;

    private LocalDateTime createdAt;
}
