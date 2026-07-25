package com.digitalheroes.pagepulse.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * Core Application Configuration class exposing global Spring Beans
 * for HTTP Client communication, Jackson JSON serialization, and timeout settings.
 */
@Configuration
public class AppConfig {

    @Value("${pagepulse.scraper.default-timeout-ms:5000}")
    private int defaultTimeoutMs;

    /**
     * Exposes a reusable Java 21 HttpClient bean with connection timeout and redirect policies.
     *
     * @return Configured HttpClient
     */
    @Bean
    public HttpClient httpClient() {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(defaultTimeoutMs))
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .build();
    }

    /**
     * Customizes Jackson ObjectMapper for clean, human-readable ISO-8601 date-time serialization.
     *
     * @return Configured ObjectMapper
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        return objectMapper;
    }
}
