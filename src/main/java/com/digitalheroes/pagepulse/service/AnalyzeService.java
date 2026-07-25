package com.digitalheroes.pagepulse.service;

import com.digitalheroes.pagepulse.dto.request.AnalyzeRequest;
import com.digitalheroes.pagepulse.dto.response.AnalyzeResponse;
import com.digitalheroes.pagepulse.util.UrlValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service orchestrator responsible for validating incoming analyze requests,
 * invoking the HTML parsing engine, and handling exception boundaries.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyzeService {

    private final HtmlParserService htmlParserService;

    /**
     * Processes an AnalyzeRequest by validating the URL and delegating parsing to HtmlParserService.
     *
     * @param request AnalyzeRequest containing the target URL
     * @return Formatted AnalyzeResponse DTO
     */
    public AnalyzeResponse analyze(AnalyzeRequest request) {
        if (request == null || request.getUrl() == null) {
            throw new IllegalArgumentException("Analyze request and target URL must not be null.");
        }

        String targetUrl = request.getUrl().trim();
        log.info("Processing page analysis request for URL: {}", targetUrl);

        // 1. Validate URL
        UrlValidator.validate(targetUrl);

        // 2. Execute Jsoup parsing and response construction
        try {
            AnalyzeResponse response = htmlParserService.parsePage(targetUrl);
            log.info("Successfully analyzed URL: {} with status code: {}", targetUrl, response.getStatus());
            return response;
        } catch (IllegalArgumentException e) {
            log.warn("Validation error while analyzing URL {}: {}", targetUrl, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unhandled error encountered during analysis of URL {}: {}", targetUrl, e.getMessage(), e);
            throw new RuntimeException("Error processing URL analysis: " + e.getMessage(), e);
        }
    }
}
