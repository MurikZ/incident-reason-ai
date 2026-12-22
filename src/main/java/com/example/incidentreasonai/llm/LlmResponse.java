package com.example.incidentreasonai.llm;

public record LlmResponse(String text, String provider, boolean fallback) {

    public static LlmResponse fallback(String text) {
        return new LlmResponse(text, "fallback", true);
    }
}