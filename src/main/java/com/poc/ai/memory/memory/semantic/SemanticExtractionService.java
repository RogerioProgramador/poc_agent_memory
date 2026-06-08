package com.poc.ai.memory.memory.semantic;

import com.poc.ai.memory.chat.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SemanticExtractionService {

    private final ChatClient chatClient;

    public List<String> extractFacts(List<ChatMessage> messages) {

        String text = messages.stream()
                .map(m -> m.getRole() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));

        String prompt = """
                Extract important user preferences as short statements.

                Rules:
                - Only extract stable preferences (not temporary requests)
                - Do NOT extract questions or one-time requests
                - Keep each statement short (one line)
                - Avoid generic phrases like "user is interested in travel"
                - Focus on travel preferences, habits, and constraints

                Return as a JSON array of strings.

                Example:
                [
                  "User prefers table format",
                  "User avoids crowded places"
                ]

                Conversation:
                """ + text;

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(new ParameterizedTypeReference<List<String>>() {});
    }
}
