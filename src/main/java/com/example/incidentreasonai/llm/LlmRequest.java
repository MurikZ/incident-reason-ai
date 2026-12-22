package com.example.incidentreasonai.llm;

import java.util.Objects;

public record LlmRequest(String prompt, int maxTokens, double temperature) {

    public LlmRequest {
        Objects.requireNonNull(prompt, "prompt must not be null");
        if (prompt.isBlank()) {
            throw new IllegalArgumentException("prompt must not be blank");
        }
        if (maxTokens <= 0) {
            throw new IllegalArgumentException("maxTokens must be > 0");
        }
        if (temperature < 0 || temperature > 2) {
            throw new IllegalArgumentException("temperature must be in [0, 2]");
        }
    }
}