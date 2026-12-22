package com.example.incidentreasonai.service;

import com.example.incidentreasonai.dto.IncidentAnalysisResponse;
import com.example.incidentreasonai.dto.IncidentReportDto;
import com.example.incidentreasonai.llm.AiGateway;
import com.example.incidentreasonai.llm.LlmRequest;
import com.example.incidentreasonai.llm.LlmResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IncidentAnalysisServiceTest {

    @Mock
    private AiGateway aiGateway;

    private IncidentAnalysisService service;

    @BeforeEach
    void setUp() {
        service = new IncidentAnalysisService(aiGateway);
    }

    @Test
    void analyze_buildsPrompt_andParsesCauses() {
        when(aiGateway.generate(any())).thenReturn(new LlmResponse(
                "1. Износ подшипника\n2. Нарушение регламента ТО\n3. Ошибка оператора",
                "internal", false));

        IncidentReportDto report = new IncidentReportDto(
                "PUMP-42", "Повышенная вибрация и шум", "HIGH", "B", "Цех 3");

        IncidentAnalysisResponse response = service.analyze(report);

        assertThat(response.equipmentId()).isEqualTo("PUMP-42");
        assertThat(response.probableCauses()).containsExactly(
                "Износ подшипника", "Нарушение регламента ТО", "Ошибка оператора");
        assertThat(response.fallback()).isFalse();
        assertThat(response.provider()).isEqualTo("internal");

        ArgumentCaptor<LlmRequest> captor = ArgumentCaptor.forClass(LlmRequest.class);
        verify(aiGateway).generate(captor.capture());
        assertThat(captor.getValue().prompt()).contains("PUMP-42", "Повышенная вибрация");
        assertThat(captor.getValue().temperature()).isEqualTo(0.2);
        assertThat(captor.getValue().maxTokens()).isEqualTo(300);
    }

    @Test
    void analyze_throws_onBlankDescription() {
        IncidentReportDto bad = new IncidentReportDto("PUMP-1", "   ", null, null, null);
        assertThatThrownBy(() -> service.analyze(bad))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("description");
    }

    @Test
    void analyze_throws_onTooLongDescription() {
        IncidentReportDto bad = new IncidentReportDto(
                "PUMP-1", "x".repeat(4001), null, null, null);
        assertThatThrownBy(() -> service.analyze(bad))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("too long");
    }

    @Test
    void analyze_returnsEmptyCauses_whenModelReturnsGarbage() {
        when(aiGateway.generate(any())).thenReturn(
                new LlmResponse("нерелевантный ответ", "internal", false));

        IncidentReportDto ok = new IncidentReportDto("PUMP-1", "шум", "LOW", null, null);
        assertThat(service.analyze(ok).probableCauses()).isEmpty();
    }

    @Test
    void analyze_marksFallback_whenGatewayReturnsFallback() {
        when(aiGateway.generate(any())).thenReturn(
                LlmResponse.fallback("Не удалось проанализировать инцидент."));

        IncidentReportDto ok = new IncidentReportDto("PUMP-1", "шум", "LOW", null, null);
        IncidentAnalysisResponse response = service.analyze(ok);

        assertThat(response.fallback()).isTrue();
        assertThat(response.provider()).isEqualTo("fallback");
    }
}