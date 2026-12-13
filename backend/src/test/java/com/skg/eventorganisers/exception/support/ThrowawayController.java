package com.skg.eventorganisers.exception.support;

import com.skg.eventorganisers.exception.BookingException;
import com.skg.eventorganisers.exception.InsufficientSeatsException;
import com.skg.eventorganisers.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Test-only controller that rethrows each mapped exception so the handler's
 * status mapping can be asserted in isolation.
 */
@RestController
@RequestMapping("/throw")
public class ThrowawayController {

    @GetMapping("/not-found")
    public void notFound() {
        throw new ResourceNotFoundException("Resource not found");
    }

    @GetMapping("/insufficient-seats")
    public void insufficientSeats() {
        throw new InsufficientSeatsException("Not enough seats");
    }

    @GetMapping("/booking")
    public void booking() {
        throw new BookingException("Booking conflict");
    }

    @GetMapping("/illegal-argument")
    public void illegalArgument() {
        throw new IllegalArgumentException("Invalid request value");
    }

    @GetMapping("/access-denied")
    public void accessDenied() {
        throw new AccessDeniedException("Forbidden operation");
    }

    @GetMapping("/runtime")
    public void runtime() {
        throw new IllegalStateException("boom-internal-detail");
    }
}
