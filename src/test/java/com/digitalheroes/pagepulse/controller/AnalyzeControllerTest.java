package com.digitalheroes.pagepulse.controller;

import com.digitalheroes.pagepulse.dto.request.AnalyzeRequest;
import com.digitalheroes.pagepulse.dto.response.AnalyzeResponse;
import com.digitalheroes.pagepulse.exception.GlobalExceptionHandler;
import com.digitalheroes.pagepulse.exception.HtmlParsingException;
import com.digitalheroes.pagepulse.exception.InvalidUrlException;
import com.digitalheroes.pagepulse.service.AnalyzeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import javax.net.ssl.SSLHandshakeException;
import java.net.SocketTimeoutException;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * REST controller tests for {@link AnalyzeController} using MockMvc and Mockito.
 * Validates HTTP contract, error mapping, and response payloads without starting the full application context.
 */
@WebMvcTest(AnalyzeController.class)
@Import(GlobalExceptionHandler.class)
@DisplayName("AnalyzeController REST API Tests")
class AnalyzeControllerTest {

    private static final String ANALYZE_ENDPOINT = "/api/analyze";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnalyzeService analyzeService;

    private AnalyzeRequest validRequest;
    private AnalyzeResponse sampleResponse;

    @BeforeEach
    void setUp() {
        validRequest = AnalyzeRequest.builder()
                .url("https://example.com")
                .build();

        sampleResponse = AnalyzeResponse.builder()
                .targetUrl("https://example.com")
                .status(200)
                .responseTime(120L)
                .title("Example Domain")
                .metaDescription("Example meta description")
                .h1Count(1)
                .imagesWithoutAlt(0)
                .wordCount(150)
                .build();
    }

    @Nested
    @DisplayName("Happy Path")
    class HappyPathTests {

        @Test
        @DisplayName("POST /api/analyze returns HTTP 200 and full AnalyzeResponse payload")
        void analyze_validUrl_returns200WithFullPayload() throws Exception {
            when(analyzeService.analyze(any(AnalyzeRequest.class))).thenReturn(sampleResponse);

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.targetUrl").value("https://example.com"))
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.responseTime").value(120))
                    .andExpect(jsonPath("$.title").value("Example Domain"))
                    .andExpect(jsonPath("$.metaDescription").value("Example meta description"))
                    .andExpect(jsonPath("$.h1Count").value(1))
                    .andExpect(jsonPath("$.imagesWithoutAlt").value(0))
                    .andExpect(jsonPath("$.wordCount").value(150));

            verify(analyzeService).analyze(any(AnalyzeRequest.class));
        }

        @Test
        @DisplayName("POST /api/analyze accepts HTTP scheme URLs")
        void analyze_httpUrl_returns200() throws Exception {
            AnalyzeRequest httpRequest = AnalyzeRequest.builder()
                    .url("http://example.com")
                    .build();

            AnalyzeResponse httpResponse = AnalyzeResponse.builder()
                    .targetUrl("http://example.com")
                    .status(200)
                    .responseTime(95L)
                    .title("Example Domain")
                    .metaDescription("HTTP example")
                    .h1Count(1)
                    .imagesWithoutAlt(0)
                    .wordCount(80)
                    .build();

            when(analyzeService.analyze(any(AnalyzeRequest.class))).thenReturn(httpResponse);

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(httpRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.targetUrl").value("http://example.com"))
                    .andExpect(jsonPath("$.status").value(200));
        }
    }

    @Nested
    @DisplayName("Invalid & Malformed URL Handling")
    class InvalidUrlTests {

        @Test
        @DisplayName("POST /api/analyze returns HTTP 400 when service throws InvalidUrlException")
        void analyze_invalidUrlScheme_returns400() throws Exception {
            when(analyzeService.analyze(any(AnalyzeRequest.class)))
                    .thenThrow(new InvalidUrlException("URL must start with http:// or https:// protocol scheme."));

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("URL must start with http:// or https:// protocol scheme."))
                    .andExpect(jsonPath("$.path").value(ANALYZE_ENDPOINT))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 400 when service throws IllegalArgumentException")
        void analyze_illegalArgument_returns400() throws Exception {
            when(analyzeService.analyze(any(AnalyzeRequest.class)))
                    .thenThrow(new IllegalArgumentException("URL cannot be empty or blank."));

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("URL cannot be empty or blank."))
                    .andExpect(jsonPath("$.path").value(ANALYZE_ENDPOINT));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 400 when request URL field is blank")
        void analyze_blankUrlField_returns400ValidationError() throws Exception {
            AnalyzeRequest blankRequest = AnalyzeRequest.builder()
                    .url("")
                    .build();

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(blankRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("url: URL cannot be blank"));

            verify(analyzeService, never()).analyze(any(AnalyzeRequest.class));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 400 when request URL fails Bean Validation")
        void analyze_malformedUrlField_returns400ValidationError() throws Exception {
            AnalyzeRequest malformedRequest = AnalyzeRequest.builder()
                    .url("not-a-valid-url")
                    .build();

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(malformedRequest)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("url: URL must be a valid HTTP or HTTPS web address"));

            verify(analyzeService, never()).analyze(any(AnalyzeRequest.class));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 500 when request body is malformed JSON")
        void analyze_malformedJsonBody_returns500() throws Exception {
            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{ \"url\": \"https://example.com\" "))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.message").value(containsString("JSON parse error")));

            verify(analyzeService, never()).analyze(any(AnalyzeRequest.class));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 400 when request body is missing url field")
        void analyze_missingUrlField_returns400ValidationError() throws Exception {
            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.message").value("url: URL cannot be blank"));
        }
    }

    @Nested
    @DisplayName("Timeout & Network Failures")
    class TimeoutAndNetworkTests {

        @Test
        @DisplayName("POST /api/analyze returns HTTP 504 when service throws SocketTimeoutException")
        void analyze_timeout_returns504GatewayTimeout() throws Exception {
            when(analyzeService.analyze(any(AnalyzeRequest.class)))
                    .thenThrow(new RuntimeException(new SocketTimeoutException("Read timed out")));

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isGatewayTimeout())
                    .andExpect(jsonPath("$.status").value(504))
                    .andExpect(jsonPath("$.message").value("Target server timed out while fetching content: Read timed out"))
                    .andExpect(jsonPath("$.path").value(ANALYZE_ENDPOINT));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 500 when service throws SSL handshake failure")
        void analyze_sslException_returns500() throws Exception {
            SSLHandshakeException sslCause = new SSLHandshakeException("PKIX path building failed");
            when(analyzeService.analyze(any(AnalyzeRequest.class)))
                    .thenThrow(new RuntimeException("Failed to fetch web page content: PKIX path building failed", sslCause));

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.message").value("An unexpected internal error occurred: Failed to fetch web page content: PKIX path building failed"))
                    .andExpect(jsonPath("$.path").value(ANALYZE_ENDPOINT));
        }
    }

    @Nested
    @DisplayName("HTTP Status Scenarios in Analysis Response")
    class ResponseStatusTests {

        @Test
        @DisplayName("POST /api/analyze returns HTTP 200 when target page responds with HTTP 404")
        void analyze_targetPage404_returns200WithStatus404InBody() throws Exception {
            AnalyzeResponse notFoundResponse = AnalyzeResponse.builder()
                    .targetUrl("https://example.com/missing-page")
                    .status(404)
                    .responseTime(80L)
                    .title("")
                    .metaDescription("")
                    .h1Count(0)
                    .imagesWithoutAlt(0)
                    .wordCount(0)
                    .build();

            when(analyzeService.analyze(any(AnalyzeRequest.class))).thenReturn(notFoundResponse);

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").value(""))
                    .andExpect(jsonPath("$.wordCount").value(0));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 200 when target page responds with HTTP 500")
        void analyze_targetPage500_returns200WithStatus500InBody() throws Exception {
            AnalyzeResponse serverErrorResponse = AnalyzeResponse.builder()
                    .targetUrl("https://example.com/error")
                    .status(500)
                    .responseTime(200L)
                    .title("")
                    .metaDescription("")
                    .h1Count(0)
                    .imagesWithoutAlt(0)
                    .wordCount(0)
                    .build();

            when(analyzeService.analyze(any(AnalyzeRequest.class))).thenReturn(serverErrorResponse);

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(500));
        }

        @Test
        @DisplayName("POST /api/analyze/unknown returns HTTP 404 for unmapped resource path")
        void analyze_unknownEndpoint_returns404() throws Exception {
            mockMvc.perform(post("/api/analyze/unknown")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.path").value("/api/analyze/unknown"));

            verify(analyzeService, never()).analyze(any(AnalyzeRequest.class));
        }
    }

    @Nested
    @DisplayName("Content Edge Cases")
    class ContentEdgeCaseTests {

        @Test
        @DisplayName("POST /api/analyze returns HTTP 200 for non-HTML response body parsed as empty metadata")
        void analyze_nonHtmlResponse_returns200WithEmptyMetadata() throws Exception {
            AnalyzeResponse nonHtmlResponse = AnalyzeResponse.builder()
                    .targetUrl("https://example.com/data.json")
                    .status(200)
                    .responseTime(60L)
                    .title("")
                    .metaDescription("")
                    .h1Count(0)
                    .imagesWithoutAlt(0)
                    .wordCount(0)
                    .build();

            when(analyzeService.analyze(any(AnalyzeRequest.class))).thenReturn(nonHtmlResponse);

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value(""))
                    .andExpect(jsonPath("$.metaDescription").value(""))
                    .andExpect(jsonPath("$.h1Count").value(0));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 200 for empty HTML response")
        void analyze_emptyResponse_returns200WithZeroMetrics() throws Exception {
            AnalyzeResponse emptyResponse = AnalyzeResponse.builder()
                    .targetUrl("https://example.com/empty")
                    .status(200)
                    .responseTime(45L)
                    .title("")
                    .metaDescription("")
                    .h1Count(0)
                    .imagesWithoutAlt(0)
                    .wordCount(0)
                    .build();

            when(analyzeService.analyze(any(AnalyzeRequest.class))).thenReturn(emptyResponse);

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.wordCount").value(0))
                    .andExpect(jsonPath("$.imagesWithoutAlt").value(0));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 200 for large HTML page metrics")
        void analyze_largeResponse_returns200WithLargeWordCount() throws Exception {
            AnalyzeResponse largeResponse = AnalyzeResponse.builder()
                    .targetUrl("https://example.com/large-article")
                    .status(200)
                    .responseTime(3500L)
                    .title("Large Article Title")
                    .metaDescription("Large article meta description")
                    .h1Count(1)
                    .imagesWithoutAlt(12)
                    .wordCount(125_000)
                    .build();

            when(analyzeService.analyze(any(AnalyzeRequest.class))).thenReturn(largeResponse);

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.wordCount").value(125_000))
                    .andExpect(jsonPath("$.responseTime").value(3500))
                    .andExpect(jsonPath("$.imagesWithoutAlt").value(12));
        }
    }

    @Nested
    @DisplayName("Server Error Handling")
    class ServerErrorTests {

        @Test
        @DisplayName("POST /api/analyze returns HTTP 500 when service throws HtmlParsingException")
        void analyze_htmlParsingException_returns500() throws Exception {
            when(analyzeService.analyze(any(AnalyzeRequest.class)))
                    .thenThrow(new HtmlParsingException("Failed to parse malformed HTML document"));

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.message").value("Failed to parse malformed HTML document"))
                    .andExpect(jsonPath("$.path").value(ANALYZE_ENDPOINT));
        }

        @Test
        @DisplayName("POST /api/analyze returns HTTP 500 when service throws unexpected RuntimeException")
        void analyze_unexpectedRuntimeException_returns500() throws Exception {
            when(analyzeService.analyze(any(AnalyzeRequest.class)))
                    .thenThrow(new RuntimeException("Unexpected downstream failure"));

            mockMvc.perform(post(ANALYZE_ENDPOINT)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(validRequest)))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.status").value(500))
                    .andExpect(jsonPath("$.message").value("An unexpected internal error occurred: Unexpected downstream failure"));
        }
    }
}
