package com.poc.ai.memory.memory.persona;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PersonaAdvisor implements CallAdvisor {

    private final PersonaService personaService;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain callAdvisorChain) {

        String userId = (String) request.context().get("userId");

        if (userId == null) {
            return callAdvisorChain.nextCall(request);
        }

        Map<String, String> persona = personaService.get(userId);
        if (persona.isEmpty()) {
            return callAdvisorChain.nextCall(request);
        }

        String personaText = persona.entrySet().stream()
                .map(e -> "- " + e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("\n"));

        return callAdvisorChain.nextCall(request.mutate()
                .context("persona", personaText)
                .build());
    }

    @Override
    public String getName() {
        return "persona-advisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
