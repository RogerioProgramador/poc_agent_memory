package com.poc.ai.memory.memory.episodic;

import com.poc.ai.memory.chat.ChatMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SummaryExtractionService {

    private final ChatClient chatClient;

    public String summarize(List<ChatMessage> messages) {

        String text = messages.stream()
                .map(m -> m.getRole() + ": " + m.getContent())
                .collect(Collectors.joining("\n"));

        String prompt = """
                Summarize this conversation as a reusable memory.
                  Examples: Trip planned, User preferences, Key suggestions, etc

                  Keep it concise (2–3 sentences).

                  Conversation:
                """ + text;

        return chatClient.prompt().user(prompt).call().content();
    }
}
