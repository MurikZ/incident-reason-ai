package com.example.incidentreasonai.domain;

import java.time.Instant;

public record Incident(
        String equipmentId,
        String description,
        String severity,
        String shift,
        String location,
        Instant reportedAt
) {}