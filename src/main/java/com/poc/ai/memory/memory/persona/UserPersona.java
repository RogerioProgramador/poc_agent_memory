package com.poc.ai.memory.memory.persona;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_persona")
@IdClass(UserPersonaId.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPersona {

    @Id
    private String userId;

    @Id
    private String key;

    private String value;

    private LocalDateTime updatedAt;
}
