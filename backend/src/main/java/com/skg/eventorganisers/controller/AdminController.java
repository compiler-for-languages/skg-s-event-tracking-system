package com.skg.eventorganisers.controller;

import com.skg.eventorganisers.dto.response.BookingResponseDTO;
import com.skg.eventorganisers.service.BookingService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Administrative endpoints. All routes are restricted to the ADMIN role by the
 * security configuration.
 */
@RestController
@RequestMapping("/api/events")
@Tag(name = "Administration", description = "Admin-only booking inspection endpoints")
public class AdminController {

    private final BookingService bookingService;

    public AdminController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/{eventId}/bookings")
    public ResponseEntity<List<BookingResponseDTO>> eventBookings(@PathVariable Long eventId) {
        return ResponseEntity.ok(bookingService.getBookingsForEvent(eventId));
    }
}
