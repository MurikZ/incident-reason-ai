package com.example.incidentreasonai.dto;

import java.util.List;

public record IncidentAnalysisResponse(
        String equipmentId,
        List<String> probableCauses,
        String rawModelText,
        String provider,
        boolean fallback
) {}