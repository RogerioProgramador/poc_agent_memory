package com.poc.ai.memory.memory.persona;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserPersonaRepository extends JpaRepository<UserPersona, UserPersonaId> {

    List<UserPersona> findByUserId(String userId);
}
