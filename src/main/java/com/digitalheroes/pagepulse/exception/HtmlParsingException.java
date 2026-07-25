package com.digitalheroes.pagepulse.exception;

/**
 * Custom runtime exception thrown when HTML fetching, network connection, or DOM parsing fails.
 */
public class HtmlParsingException extends RuntimeException {

    public HtmlParsingException(String message) {
        super(message);
    }

    public HtmlParsingException(String message, Throwable cause) {
        super(message, cause);
    }
}
