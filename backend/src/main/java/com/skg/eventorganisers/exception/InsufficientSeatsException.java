package com.skg.eventorganisers.exception;

/**
 * Thrown when a booking requests more tickets than the event can serve.
 * Mapped to HTTP 409 (booking conflict).
 */
public class InsufficientSeatsException extends RuntimeException {

    public InsufficientSeatsException(String message) {
        super(message);
    }
}
