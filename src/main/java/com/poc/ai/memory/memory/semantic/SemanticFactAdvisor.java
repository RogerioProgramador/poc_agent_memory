package com.poc.ai.memory.memory.semantic;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SemanticFactAdvisor implements CallAdvisor {

    private final SemanticMemoryService semanticService;
    private final EmbeddingModel embeddingModel;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain callAdvisorChain) {

        String userId = (String) request.context().get("userId");
        String query = request.prompt().getUserMessage().getText();

        float[] queryEmbedding = embeddingModel.embed(query);

        List<String> facts = semanticService.findRelevantFacts(userId, queryEmbedding);
        if (facts.isEmpty()) {
            return callAdvisorChain.nextCall(request);
        }

        String semanticText = String.join("\n", facts);

        return callAdvisorChain.nextCall(request.mutate()
                .context("semantic", semanticText)
                .build());
    }

    @Override
    public String getName() {
        return "semantic-advisor";
    }

    @Override
    public int getOrder() {
        return 2;
    }
}
