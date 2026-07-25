package com.digitalheroes.pagepulse.util;

/**
 * Global application constants to eliminate magic numbers and hardcoded strings.
 */
public final class AppConstants {

    private AppConstants() {
        // Private constructor to prevent instantiation
    }

    // -------------------------------------------------------------------
    // Timeout Constants (in milliseconds)
    // -------------------------------------------------------------------
    public static final int DEFAULT_TIMEOUT_MS = 5000;
    public static final int MAX_TIMEOUT_MS = 15000;
    public static final int MIN_TIMEOUT_MS = 1000;

    // -------------------------------------------------------------------
    // HTTP & Scraper Headers
    // -------------------------------------------------------------------
    public static final String DEFAULT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36 PagePulse/1.0";
    public static final String HTTP_SCHEME_PREFIX = "http://";
    public static final String HTTPS_SCHEME_PREFIX = "https://";

    // -------------------------------------------------------------------
    // DOM Selectors
    // -------------------------------------------------------------------
    public static final String SELECTOR_NOISE_ELEMENTS = "script, style, noscript, svg, iframe, option";
    public static final String SELECTOR_META_DESCRIPTION = "meta[name=description i], meta[name=Description]";
    public static final String SELECTOR_OG_DESCRIPTION = "meta[property=og:description]";
    public static final String SELECTOR_TITLE = "title";
    public static final String SELECTOR_H1 = "h1";
    public static final String SELECTOR_IMG = "img";
    public static final String ATTR_CONTENT = "content";
    public static final String ATTR_ALT = "alt";

    // -------------------------------------------------------------------
    // Validation & Exception Messages
    // -------------------------------------------------------------------
    public static final String MSG_URL_EMPTY = "URL cannot be empty or blank.";
    public static final String MSG_INVALID_PROTOCOL = "URL must start with http:// or https:// protocol scheme.";
    public static final String MSG_INVALID_HOST = "URL host domain name is missing or invalid.";
    public static final String MSG_MALFORMED_URL_PREFIX = "Malformed URL structure: ";
    public static final String MSG_FETCH_FAILED_PREFIX = "Failed to fetch web page content: ";
    public static final String MSG_TIMEOUT_PREFIX = "Target server timed out while fetching content: ";
    public static final String MSG_RESOURCE_NOT_FOUND_PREFIX = "The requested resource was not found: ";
    public static final String MSG_INTERNAL_ERROR_PREFIX = "An unexpected internal error occurred: ";
}
