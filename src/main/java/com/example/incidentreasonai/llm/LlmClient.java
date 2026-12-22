package com.example.incidentreasonai.llm;

public interface LlmClient {

    String providerName();

    LlmResponse generate(LlmRequest request);
}