package com.skg.eventorganisers.controller;

import com.skg.eventorganisers.dto.response.ApiResponseDTO;
import com.skg.eventorganisers.dto.response.BookingResponseDTO;
import com.skg.eventorganisers.service.BookingService;
import com.skg.eventorganisers.util.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Customer booking management endpoints")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/me")
    public ResponseEntity<List<BookingResponseDTO>> myBookings(Authentication authentication) {
        return ResponseEntity.ok(
                bookingService.getMyBookings(SecurityUtils.currentUsername(authentication)));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponseDTO> cancelBooking(@PathVariable Long id,
                                                            Authentication authentication) {
        return ResponseEntity.ok(
                bookingService.cancelBooking(id, SecurityUtils.currentUsername(authentication)));
    }
}
