package com.example.incidentreasonai.controller;

import com.example.incidentreasonai.dto.IncidentAnalysisResponse;
import com.example.incidentreasonai.dto.IncidentReportDto;
import com.example.incidentreasonai.service.IncidentAnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/incidents")
public class IncidentAnalysisController {

    private final IncidentAnalysisService service;

    public IncidentAnalysisController(IncidentAnalysisService service) {
        this.service = service;
    }

    @PostMapping("/analyze")
    public ResponseEntity<IncidentAnalysisResponse> analyze(
            @Valid @RequestBody IncidentReportDto report) {
        return ResponseEntity.ok(service.analyze(report));
    }
}