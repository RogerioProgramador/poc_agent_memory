package com.poc.ai.memory.memory.episodic;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "conversation_summary")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationSummary {

    @Id
    private UUID conversationId;

    private String userId;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "vector(768)")
    private float[] embedding;

    private LocalDateTime createdAt;
}
