package com.skg.eventorganisers.exception;

/**
 * Thrown when a uniqueness constraint would be violated (e.g. event code or
 * email already in use). Mapped to HTTP 409.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
