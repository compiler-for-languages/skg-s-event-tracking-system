package com.skg.eventorganisers.mapper;

import com.skg.eventorganisers.dto.response.BookingResponseDTO;
import com.skg.eventorganisers.entity.Booking;

/**
 * Maps {@link Booking} entities to response DTOs.
 */
public final class BookingMapper {

    private BookingMapper() {
    }

    public static BookingResponseDTO toResponse(Booking booking) {
        BookingResponseDTO dto = new BookingResponseDTO();
        dto.setId(booking.getId());
        dto.setBookingReference(booking.getBookingReference());
        dto.setEventId(booking.getEvent().getId());
        dto.setEventName(booking.getEvent().getName());
        dto.setEventDate(booking.getEvent().getEventDate());
        dto.setEventTime(booking.getEvent().getEventTime());
        dto.setVenue(booking.getEvent().getVenue());
        dto.setTickets(booking.getTickets());
        dto.setTotalPrice(booking.getTotalPrice());
        dto.setStatus(booking.getStatus());
        dto.setBookingDate(booking.getBookingDate());
        return dto;
    }
}
