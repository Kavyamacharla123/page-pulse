package com.digitalheroes.pagepulse.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class UrlValidatorTest {

    @Test
    @DisplayName("HTTP Scheme: Should pass validation for valid HTTP URL")
    void testValidHttpUrl() {
        String httpUrl = "http://example.com";
        assertDoesNotThrow(() -> UrlValidator.validate(httpUrl));
        assertTrue(UrlValidator.isValid(httpUrl));
    }

    @Test
    @DisplayName("HTTPS Scheme: Should pass validation for valid HTTPS URL with path and query parameters")
    void testValidHttpsUrl() {
        String httpsUrl = "https://subdomain.example.org/api/v1?query=test#hash";
        assertDoesNotThrow(() -> UrlValidator.validate(httpsUrl));
        assertTrue(UrlValidator.isValid(httpsUrl));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "ftp://files.example.com",
            "file:///C:/local/file.txt",
            "javascript:void(0)",
            "example.com",
            "http://",
            "https://"
    })
    @DisplayName("Malformed URLs: Should throw IllegalArgumentException for non-HTTP/HTTPS or malformed URLs")
    void testMalformedUrls(String malformedUrl) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> UrlValidator.validate(malformedUrl)
        );
        assertNotNull(exception.getMessage());
        assertFalse(UrlValidator.isValid(malformedUrl));
    }

    @Test
    @DisplayName("Empty URL: Should throw IllegalArgumentException for blank and empty strings")
    void testEmptyUrl() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> UrlValidator.validate("   ")
        );
        assertEquals("URL cannot be empty or blank.", exception.getMessage());
        assertFalse(UrlValidator.isValid("   "));
    }

    @Test
    @DisplayName("Null URL: Should throw IllegalArgumentException when URL is null")
    void testNullUrl() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> UrlValidator.validate(null)
        );
        assertEquals("URL cannot be empty or blank.", exception.getMessage());
        assertFalse(UrlValidator.isValid(null));
    }
}
