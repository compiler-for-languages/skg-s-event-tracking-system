package com.skg.eventorganisers.exception;

/**
 * Business rule violation on a booking. Mapped to HTTP 409 (booking conflict).
 */
public class BookingException extends RuntimeException {

    public BookingException(String message) {
        super(message);
    }
}
