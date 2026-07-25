package com.digitalheroes.pagepulse.exception;

/**
 * Custom runtime exception thrown when an invalid, malformed, or unsupported URL is provided.
 */
public class InvalidUrlException extends RuntimeException {

    public InvalidUrlException(String message) {
        super(message);
    }

    public InvalidUrlException(String message, Throwable cause) {
        super(message, cause);
    }
}
