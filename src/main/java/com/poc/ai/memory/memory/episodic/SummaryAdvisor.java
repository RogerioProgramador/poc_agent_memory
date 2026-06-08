package com.poc.ai.memory.memory.episodic;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SummaryAdvisor implements CallAdvisor {

    private final EmbeddingModel embeddingModel;
    private final EpisodicMemoryService episodicService;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {

        String userId = (String) request.context().get("userId");

        String query = request.prompt().getUserMessage().getText();
        float[] queryEmbedding = embeddingModel.embed(query);

        List<ConversationSummary> summaries = episodicService.findSimilar(userId, queryEmbedding);

        if (summaries.isEmpty()) {
            return chain.nextCall(request);
        }

        String summaryText = summaries.stream()
                .map(ConversationSummary::getSummary)
                .collect(Collectors.joining("\n"));

        return chain.nextCall(request.mutate()
                .context("episodic", summaryText)
                .build());
    }

    @Override
    public String getName() {
        return "summary-advisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
