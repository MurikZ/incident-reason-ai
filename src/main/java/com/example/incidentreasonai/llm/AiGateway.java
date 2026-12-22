package com.example.incidentreasonai.llm;

import com.example.incidentreasonai.config.LlmProperties;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AiGateway {

    private static final Logger log = LoggerFactory.getLogger(AiGateway.class);

    private final Map<String, LlmClient> clients;
    private final LlmProperties properties;
    private final MeterRegistry meterRegistry;

    public AiGateway(List<LlmClient> clients,
                     LlmProperties properties,
                     MeterRegistry meterRegistry) {
        this.clients = clients.stream()
                .collect(Collectors.toMap(LlmClient::providerName, Function.identity()));
        this.properties = properties;
        this.meterRegistry = meterRegistry;
        log.info("AiGateway initialized with providers: {}", this.clients.keySet());
    }

    public LlmResponse generate(LlmRequest request) {
        String active = properties.getActiveProvider();
        LlmClient client = clients.get(active);
        if (client == null) {
            throw new IllegalStateException("Unknown LLM provider: " + active);
        }

        int retries = Math.max(0, properties.getProviders().get(active).getRetries());
        RuntimeException last = null;

        for (int attempt = 0; attempt <= retries; attempt++) {
            try {
                LlmResponse response = client.generate(request);
                meterRegistry.counter("llm.requests",
                        "provider", client.providerName(),
                        "status", "success").increment();
                return response;
            } catch (RuntimeException e) {
                last = e;
                meterRegistry.counter("llm.requests",
                        "provider", client.providerName(),
                        "status", "error").increment();
                log.warn("LLM call failed: provider={}, attempt={}/{}",
                        client.providerName(), attempt + 1, retries + 1, e);
            }
        }

        return fallback(request, last);
    }

    private LlmResponse fallback(LlmRequest request, RuntimeException cause) {
        log.error("All retries exhausted for provider={}, trying fallback",
                properties.getActiveProvider(), cause);

        for (Map.Entry<String, LlmClient> entry : clients.entrySet()) {
            if (entry.getKey().equals(properties.getActiveProvider())) {
                continue;
            }
            try {
                LlmResponse response = entry.getValue().generate(request);
                meterRegistry.counter("llm.requests",
                        "provider", entry.getKey(),
                        "status", "fallback_success").increment();
                return new LlmResponse(response.text(), entry.getKey(), true);
            } catch (RuntimeException ignored) {
                // пробуем следующего
            }
        }

        return LlmResponse.fallback(
                "Не удалось проанализировать инцидент. Требуется ручной разбор инженером.");
    }
}