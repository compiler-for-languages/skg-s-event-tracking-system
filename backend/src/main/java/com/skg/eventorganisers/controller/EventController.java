package com.skg.eventorganisers.controller;

import com.skg.eventorganisers.dto.request.AddSeatsRequestDTO;
import com.skg.eventorganisers.dto.request.BookingRequestDTO;
import com.skg.eventorganisers.dto.request.EventRequestDTO;
import com.skg.eventorganisers.dto.response.ApiResponseDTO;
import com.skg.eventorganisers.dto.response.BookingResponseDTO;
import com.skg.eventorganisers.dto.response.EventResponseDTO;
import com.skg.eventorganisers.entity.enums.EventCategory;
import com.skg.eventorganisers.service.BookingService;
import com.skg.eventorganisers.service.EventService;
import com.skg.eventorganisers.util.SecurityUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/events")
@Tag(name = "Events", description = "Event catalogue, search and ticket booking endpoints")
public class EventController {

    private final EventService eventService;
    private final BookingService bookingService;

    public EventController(EventService eventService, BookingService bookingService) {
        this.eventService = eventService;
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<EventResponseDTO> createEvent(@Valid @RequestBody EventRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(eventService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<EventResponseDTO>> listEvents(
            @RequestParam(name = "upcoming", defaultValue = "false") boolean upcoming) {
        return ResponseEntity.ok(eventService.getAllEvents(upcoming));
    }

    @GetMapping("/search")
    public ResponseEntity<List<EventResponseDTO>> searchEvents(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "venue", required = false) String venue,
            @RequestParam(name = "category", required = false) EventCategory category,
            @RequestParam(name = "dateFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam(name = "dateTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,
            @RequestParam(name = "minPrice", required = false) BigDecimal minPrice,
            @RequestParam(name = "maxPrice", required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(
                eventService.searchEvents(name, venue, category, dateFrom, dateTo, minPrice, maxPrice));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponseDTO> getEvent(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getEvent(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EventResponseDTO> updateEvent(@PathVariable Long id,
                                                        @Valid @RequestBody EventRequestDTO request) {
        return ResponseEntity.ok(eventService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO> deleteEvent(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.ok(ApiResponseDTO.of(HttpStatus.OK.value(), "Event deleted successfully"));
    }

    @PostMapping("/{id}/add-seats")
    public ResponseEntity<EventResponseDTO> addSeats(@PathVariable Long id,
                                                     @Valid @RequestBody AddSeatsRequestDTO request) {
        return ResponseEntity.ok(eventService.addSeats(id, request));
    }

    @PostMapping("/{id}/book")
    public ResponseEntity<BookingResponseDTO> bookTickets(@PathVariable Long id,
                                                          @Valid @RequestBody BookingRequestDTO request,
                                                          Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookingService.bookTickets(id, SecurityUtils.currentUsername(authentication), request));
    }
}
