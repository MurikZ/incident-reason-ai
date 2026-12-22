package com.example.incidentreasonai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IncidentReportDto(
        @NotBlank(message = "equipmentId is required")
        String equipmentId,

        @NotBlank(message = "description is required")
        @Size(max = 4000, message = "description too long (max 4000)")
        String description,

        String severity,
        String shift,
        String location
) {}