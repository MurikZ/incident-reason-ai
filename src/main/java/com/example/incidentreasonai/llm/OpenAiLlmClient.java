package com.example.incidentreasonai.llm;

import com.example.incidentreasonai.config.LlmProperties;
import org.springframework.stereotype.Component;

@Component
public class OpenAiLlmClient implements LlmClient {

    private final LlmProperties.Provider config;

    public OpenAiLlmClient(LlmProperties properties) {
        this.config = properties.getProviders().get("openai");
    }

    @Override
    public String providerName() {
        return "openai";
    }

    @Override
    public LlmResponse generate(LlmRequest request) {
        String text = """
                1. Износ подшипникового узла насоса
                2. Нарушение регламента технического обслуживания
                3. Ошибка оператора при пуске оборудования
                """;
        return new LlmResponse(text, providerName(), false);
    }
}