package com.poc.ai.memory.memory.persona;

import com.poc.ai.memory.chat.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonaExtractionService {

    private final ChatClient chatClient;

    public Map<String, String> extract(List<ChatMessage> messages) {

        String text = messages.stream()
                .map(m -> m.getRole() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));

        String prompt = """
                Extract ONLY long-term user preferences and personal attributes.

                ONLY extract stable traits such as:
                         - diet (vegetarian, vegan, etc.)
                         - travel style (budget, luxury, comfortable)
                         - family info (kids, spouse)
                         - city, country, etc

                 DO NOT extract:
                 - user requests (e.g., "suggest food", "plan trip")
                 - temporary intents
                 - questions

                 Return ONLY valid JSON.
                 Use simple key-value pairs (string to string), Do not return array, instead use comma-separated string.

                 If nothing relevant is found, return {}.

                 Conversation:
                """ + text;

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(new ParameterizedTypeReference<Map<String, String>>() {});
    }
}
