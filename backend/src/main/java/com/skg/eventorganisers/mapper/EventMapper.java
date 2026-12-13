package com.skg.eventorganisers.mapper;

import com.skg.eventorganisers.dto.request.EventRequestDTO;
import com.skg.eventorganisers.dto.response.EventResponseDTO;
import com.skg.eventorganisers.entity.Event;

import java.time.LocalDateTime;

/**
 * Maps between {@link Event} entities and event DTOs.
 */
public final class EventMapper {

    private EventMapper() {
    }

    public static EventResponseDTO toResponse(Event event) {
        EventResponseDTO dto = new EventResponseDTO();
        dto.setId(event.getId());
        dto.setEventCode(event.getEventCode());
        dto.setName(event.getName());
        dto.setDescription(event.getDescription());
        dto.setVenue(event.getVenue());
        dto.setCategory(event.getCategory());
        dto.setEventDate(event.getEventDate());
        dto.setEventTime(event.getEventTime());
        dto.setTicketPrice(event.getTicketPrice());
        dto.setTotalSeats(event.getTotalSeats());
        dto.setAvailableSeats(event.getAvailableSeats());
        dto.setStatus(resolveStatus(event));
        dto.setCreatedAt(event.getCreatedAt());
        dto.setUpdatedAt(event.getUpdatedAt());
        return dto;
    }

    /**
     * Copies request values onto an entity and keeps {@code eventTime} in sync
     * with the authoritative {@code eventDate} timestamp.
     */
    public static void applyRequest(Event event, EventRequestDTO request) {
        event.setName(request.getName().trim());
        event.setDescription(request.getDescription());
        event.setVenue(request.getVenue().trim());
        event.setCategory(request.getCategory());
        event.setEventDate(request.getEventDate());
        event.setEventTime(request.getEventDate().toLocalTime());
        event.setTicketPrice(request.getTicketPrice());
        event.setTotalSeats(request.getTotalSeats());
    }

    private static String resolveStatus(Event event) {
        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            return "PAST";
        }
        return event.getAvailableSeats() != null && event.getAvailableSeats() == 0 ? "SOLD_OUT" : "UPCOMING";
    }
}
