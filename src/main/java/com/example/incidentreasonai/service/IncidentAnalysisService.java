package com.example.incidentreasonai.service;

import com.example.incidentreasonai.dto.IncidentAnalysisResponse;
import com.example.incidentreasonai.dto.IncidentReportDto;
import com.example.incidentreasonai.llm.AiGateway;
import com.example.incidentreasonai.llm.LlmRequest;
import com.example.incidentreasonai.llm.LlmResponse;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class IncidentAnalysisService {

    private final AiGateway aiGateway;

    public IncidentAnalysisService(AiGateway aiGateway) {
        this.aiGateway = aiGateway;
    }

    public IncidentAnalysisResponse analyze(IncidentReportDto report) {
        validate(report);

        LlmRequest request = new LlmRequest(buildPrompt(report), 300, 0.2);
        LlmResponse response = aiGateway.generate(request);

        List<String> causes = parseCauses(response.text());

        return new IncidentAnalysisResponse(
                report.equipmentId(),
                causes,
                sanitize(response.text()),
                response.provider(),
                response.fallback()
        );
    }

    private void validate(IncidentReportDto report) {
        if (report == null) {
            throw new IllegalArgumentException("report is required");
        }
        if (report.equipmentId() == null || report.equipmentId().isBlank()) {
            throw new IllegalArgumentException("equipmentId is required");
        }
        if (report.description() == null || report.description().isBlank()) {
            throw new IllegalArgumentException("description is required");
        }
        if (report.description().length() > 4000) {
            throw new IllegalArgumentException("description too long (max 4000)");
        }
    }

    private String buildPrompt(IncidentReportDto r) {
        return """
                Ты — ассистент инженера по надёжности на производстве.
                Проанализируй отчёт об инциденте и выдели 3–5 вероятных причин.
                Не выдумывай данные, которых нет в отчёте.
                Не давай медицинских и юридических заключений.
                Ответ — нумерованный список причин.

                Оборудование: %s
                Критичность: %s
                Смена: %s
                Локация: %s
                Описание: %s
                """.formatted(
                r.equipmentId(),
                nullSafe(r.severity(), "не указана"),
                nullSafe(r.shift(), "не указана"),
                nullSafe(r.location(), "не указана"),
                r.description());
    }

    private List<String> parseCauses(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .filter(s -> s.matches("^\\d+[.)].*") || s.startsWith("-"))
                .map(s -> s.replaceFirst("^\\d+[.)]\\s*", "").replaceFirst("^-\\s*", ""))
                .limit(5)
                .toList();
    }

    private String sanitize(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        return trimmed.length() <= 2000 ? trimmed : trimmed.substring(0, 2000);
    }

    private String nullSafe(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }
}