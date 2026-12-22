package com.example.incidentreasonai.llm;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class InternalLlmClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(InternalLlmClient.class);

    @Override
    public String providerName() {
        return "internal";
    }

    @Override
    public LlmResponse generate(LlmRequest request) {
        log.info("Internal LLM request: maxTokens={}, temperature={}",
                request.maxTokens(), request.temperature());

        String text = """
                1. Износ оборудования
                2. Нарушение регламента ТО
                3. Ошибка оператора
                """;
        return new LlmResponse(text, providerName(), false);
    }
}