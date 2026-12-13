package com.skg.eventorganisers.exception;

/**
 * Thrown when an event lookup fails. Mapped to HTTP 404.
 */
public class EventNotFoundException extends ResourceNotFoundException {

    public EventNotFoundException(Long eventId) {
        super("Event not found with id: " + eventId);
    }

    public EventNotFoundException(String message) {
        super(message);
    }
}
