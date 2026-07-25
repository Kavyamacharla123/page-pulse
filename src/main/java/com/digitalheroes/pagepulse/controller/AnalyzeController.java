package com.digitalheroes.pagepulse.controller;

import com.digitalheroes.pagepulse.dto.request.AnalyzeRequest;
import com.digitalheroes.pagepulse.dto.response.AnalyzeResponse;
import com.digitalheroes.pagepulse.service.AnalyzeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller exposing end-user APIs for page analysis.
 */
@Slf4j
@RestController
@RequestMapping("/api/analyze")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnalyzeController {

    private final AnalyzeService analyzeService;

    /**
     * POST /api/analyze
     * Accepts an AnalyzeRequest JSON payload, validates input, and returns page analytics.
     *
     * @param request Validated AnalyzeRequest payload containing target URL
     * @return ResponseEntity containing AnalyzeResponse DTO with HTTP 200 OK
     */
    @PostMapping
    public ResponseEntity<AnalyzeResponse> analyzePage(@Valid @RequestBody AnalyzeRequest request) {
        log.info("Received REST API request: POST /api/analyze for URL: {}", request.getUrl());
        AnalyzeResponse response = analyzeService.analyze(request);
        return ResponseEntity.ok(response);
    }
}
