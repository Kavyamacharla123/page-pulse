package com.digitalheroes.pagepulse.util;

import java.net.URI;
import java.net.URISyntaxException;

/**
 * Utility for strict URL validation enforcing HTTP/HTTPS protocols and valid syntax.
 */
public class UrlValidator {

    private UrlValidator() {
        // Private constructor to prevent instantiation of utility class
    }

    /**
     * Validates an incoming URL string.
     * Throws IllegalArgumentException with meaningful error messages if invalid.
     *
     * @param url the URL string to validate
     */
    public static void validate(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be empty or blank.");
        }

        String trimmedUrl = url.trim();

        // Check for HTTP / HTTPS protocol scheme
        String lowerCaseUrl = trimmedUrl.toLowerCase();
        if (!lowerCaseUrl.startsWith("http://") && !lowerCaseUrl.startsWith("https://")) {
            throw new IllegalArgumentException("URL must start with http:// or https:// protocol scheme.");
        }

        // Check for URI / URL syntax correctness
        try {
            URI uri = new URI(trimmedUrl);
            if (uri.getHost() == null || uri.getHost().trim().isEmpty()) {
                throw new IllegalArgumentException("URL host domain name is missing or invalid.");
            }
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Malformed URL structure: " + e.getReason());
        }
    }

    /**
     * Safe boolean check for URL validity.
     *
     * @param url the URL string to test
     * @return true if URL is valid HTTP/HTTPS URL, false otherwise
     */
    public static boolean isValid(String url) {
        try {
            validate(url);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
