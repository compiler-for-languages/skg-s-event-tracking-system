package com.skg.eventorganisers.service.impl;

import com.skg.eventorganisers.dto.request.BookingRequestDTO;
import com.skg.eventorganisers.dto.response.BookingResponseDTO;
import com.skg.eventorganisers.entity.Booking;
import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.User;
import com.skg.eventorganisers.entity.enums.BookingStatus;
import com.skg.eventorganisers.exception.BookingException;
import com.skg.eventorganisers.exception.EventNotFoundException;
import com.skg.eventorganisers.exception.InsufficientSeatsException;
import com.skg.eventorganisers.exception.ResourceNotFoundException;
import com.skg.eventorganisers.mapper.BookingMapper;
import com.skg.eventorganisers.repository.BookingRepository;
import com.skg.eventorganisers.repository.EventRepository;
import com.skg.eventorganisers.repository.UserRepository;
import com.skg.eventorganisers.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Ticket reservation and cancellation.
 *
 * <p><strong>Overselling prevention.</strong> The seat inventory in the EVENTS
 * table is protected by three independent layers:</p>
 * <ol>
 *   <li>A pessimistic row lock ({@code SELECT ... FOR UPDATE}) serialises
 *       concurrent booking transactions on the same event;</li>
 *   <li>An atomic conditional {@code UPDATE ... WHERE available_seats >= :tickets}
 *       returns zero rows when inventory is exhausted, regardless of locking
 *       behaviour;</li>
 *   <li>A database CHECK constraint guarantees {@code available_seats >= 0}.</li>
 * </ol>
 * <p>The backend is always the final authority on ticket availability; the
 * frontend never decides whether a booking can proceed.</p>
 */
@Service
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              EventRepository eventRepository,
                              UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public BookingResponseDTO bookTickets(Long eventId, String userEmail, BookingRequestDTO request) {
        int tickets = request.getTickets() == null ? 0 : request.getTickets();
        if (tickets < 1) {
            throw new IllegalArgumentException("Ticket count must be at least one");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new BookingException("Past events cannot be booked");
        }
        if (event.getAvailableSeats() < tickets) {
            throw new InsufficientSeatsException(
                    "Only " + event.getAvailableSeats() + " seat(s) available for event " + event.getEventCode());
        }

        int updatedRows = eventRepository.decreaseAvailableSeats(eventId, tickets);
        if (updatedRows == 0) {
            throw new InsufficientSeatsException("Requested seats are no longer available for event "
                    + event.getEventCode());
        }
        // Keep the in-memory snapshot aligned with the atomic decrement above.
        event.setAvailableSeats(event.getAvailableSeats() - tickets);

        BigDecimal totalPrice = event.getTicketPrice().multiply(BigDecimal.valueOf(tickets));

        Booking booking = new Booking();
        booking.setBookingReference("SKG-BOOK-" + bookingRepository.nextBookingReferenceSequence());
        booking.setUser(user);
        booking.setEvent(event);
        booking.setTickets(tickets);
        booking.setTotalPrice(totalPrice);
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);

        Booking saved = bookingRepository.save(booking);
        log.info("Booking {} created: {} ticket(s) on event {} for {}",
                saved.getBookingReference(), tickets, event.getEventCode(), userEmail);
        return BookingMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getMyBookings(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
        return bookingRepository.findByUserIdOrderByBookingDateDesc(user.getId())
                .stream()
                .map(BookingMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public BookingResponseDTO cancelBooking(Long bookingId, String userEmail) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        if (!booking.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("Only the booking owner can cancel this booking");
        }
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingException("Booking " + booking.getBookingReference() + " is already cancelled");
        }

        Event event = eventRepository.findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow(() -> new EventNotFoundException(booking.getEvent().getId()));

        if (!event.getEventDate().isAfter(LocalDateTime.now())) {
            throw new BookingException("Cancellations are only allowed before the event starts");
        }

        int updatedRows = eventRepository.increaseAvailableSeats(event.getId(), booking.getTickets());
        if (updatedRows == 0) {
            throw new BookingException("Unable to return seats for booking " + booking.getBookingReference());
        }
        event.setAvailableSeats(event.getAvailableSeats() + booking.getTickets());

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);
        log.info("Booking {} cancelled by {}", saved.getBookingReference(), userEmail);
        return BookingMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDTO> getBookingsForEvent(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new EventNotFoundException(eventId);
        }
        return bookingRepository.findByEventIdOrderByBookingDateDesc(eventId)
                .stream()
                .map(BookingMapper::toResponse)
                .toList();
    }
}
