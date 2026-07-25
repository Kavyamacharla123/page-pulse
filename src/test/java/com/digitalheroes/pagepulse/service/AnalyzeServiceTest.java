package com.digitalheroes.pagepulse.service;

import com.digitalheroes.pagepulse.dto.request.AnalyzeRequest;
import com.digitalheroes.pagepulse.dto.response.AnalyzeResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyzeServiceTest {

    @Mock
    private HtmlParserService htmlParserService;

    @InjectMocks
    private AnalyzeService analyzeService;

    private AnalyzeRequest validRequest;
    private AnalyzeResponse expectedResponse;

    @BeforeEach
    void setUp() {
        validRequest = AnalyzeRequest.builder()
                .url("https://example.com")
                .build();

        expectedResponse = AnalyzeResponse.builder()
                .targetUrl("https://example.com")
                .status(200)
                .responseTime(150L)
                .title("Example Domain")
                .metaDescription("Example domain for documentation")
                .h1Count(1)
                .imagesWithoutAlt(0)
                .wordCount(120)
                .build();
    }

    @Test
    @DisplayName("Happy Path: Should successfully analyze valid URL and return AnalyzeResponse")
    void analyze_HappyPath_ReturnsAnalyzeResponse() {
        // Given
        when(htmlParserService.parsePage("https://example.com")).thenReturn(expectedResponse);

        // When
        AnalyzeResponse actualResponse = analyzeService.analyze(validRequest);

        // Then
        assertNotNull(actualResponse);
        assertEquals(200, actualResponse.getStatus());
        assertEquals(150L, actualResponse.getResponseTime());
        assertEquals("Example Domain", actualResponse.getTitle());
        assertEquals(1, actualResponse.getH1Count());
        assertEquals(120, actualResponse.getWordCount());

        verify(htmlParserService, times(1)).parsePage("https://example.com");
    }

    @Test
    @DisplayName("Invalid URL: Should throw IllegalArgumentException for malformed protocol scheme")
    void analyze_InvalidUrl_ThrowsIllegalArgumentException() {
        // Given
        AnalyzeRequest invalidRequest = AnalyzeRequest.builder()
                .url("ftp://invalid-url.com")
                .build();

        // When & Then
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> analyzeService.analyze(invalidRequest)
        );

        assertTrue(exception.getMessage().contains("must start with http:// or https://"));
        verify(htmlParserService, never()).parsePage(anyString());
    }

    @Test
    @DisplayName("Timeout Error: Should rethrow RuntimeException when parser service encounters timeout")
    void analyze_Timeout_ThrowsRuntimeException() {
        // Given
        when(htmlParserService.parsePage("https://example.com"))
                .thenThrow(new RuntimeException("Connection timed out after 5000ms"));

        // When & Then
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> analyzeService.analyze(validRequest)
        );

        assertTrue(exception.getMessage().contains("Connection timed out"));
        verify(htmlParserService, times(1)).parsePage("https://example.com");
    }
}
