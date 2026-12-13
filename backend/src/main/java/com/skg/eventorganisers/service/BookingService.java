package com.skg.eventorganisers.service;

import com.skg.eventorganisers.dto.request.BookingRequestDTO;
import com.skg.eventorganisers.dto.response.BookingResponseDTO;

import java.util.List;

public interface BookingService {

    BookingResponseDTO bookTickets(Long eventId, String userEmail, BookingRequestDTO request);

    List<BookingResponseDTO> getMyBookings(String userEmail);

    BookingResponseDTO cancelBooking(Long bookingId, String userEmail);

    List<BookingResponseDTO> getBookingsForEvent(Long eventId);
}
