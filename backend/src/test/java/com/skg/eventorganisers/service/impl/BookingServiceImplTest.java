package com.skg.eventorganisers.service.impl;

import com.skg.eventorganisers.dto.request.BookingRequestDTO;
import com.skg.eventorganisers.dto.response.BookingResponseDTO;
import com.skg.eventorganisers.entity.Booking;
import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.User;
import com.skg.eventorganisers.entity.enums.BookingStatus;
import com.skg.eventorganisers.entity.enums.EventCategory;
import com.skg.eventorganisers.entity.enums.UserRole;
import com.skg.eventorganisers.exception.BookingException;
import com.skg.eventorganisers.exception.EventNotFoundException;
import com.skg.eventorganisers.exception.InsufficientSeatsException;
import com.skg.eventorganisers.repository.BookingRepository;
import com.skg.eventorganisers.repository.EventRepository;
import com.skg.eventorganisers.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {

    private static final String CUSTOMER_EMAIL = "customer@example.com";
    private static final String OTHER_EMAIL = "other@example.com";

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    private BookingServiceImpl bookingService;

    @BeforeEach
    void setUp() {
        bookingService = new BookingServiceImpl(bookingRepository, eventRepository, userRepository);
    }

    private User user(String email) {
        User user = new User("Customer", email, "encoded", UserRole.CUSTOMER);
        user.setId(1L);
        return user;
    }

    private Event futureEvent(int availableSeats) {
        Event event = new Event();
        event.setId(10L);
        event.setEventCode("TECH-CONF-2026");
        event.setName("Tech Conference");
        event.setVenue("Bengaluru Convention Centre");
        event.setCategory(EventCategory.CONFERENCE);
        event.setEventDate(LocalDateTime.now().plusDays(30).withNano(0));
        event.setEventTime(event.getEventDate().toLocalTime());
        event.setTicketPrice(new BigDecimal("1000.00"));
        event.setTotalSeats(100);
        event.setAvailableSeats(availableSeats);
        return event;
    }

    private Event pastEvent() {
        Event event = futureEvent(50);
        event.setEventDate(LocalDateTime.now().minusDays(2).withNano(0));
        event.setEventTime(event.getEventDate().toLocalTime());
        return event;
    }

    private Booking booking(Event event, User owner, BookingStatus status) {
        Booking booking = new Booking();
        booking.setId(1L);
        booking.setBookingReference("SKG-BOOK-1001");
        booking.setEvent(event);
        booking.setUser(owner);
        booking.setTickets(2);
        booking.setTotalPrice(new BigDecimal("2000.00"));
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(status);
        return booking;
    }

    @Test
    @DisplayName("Booking stores the booking at the ticket price at booking time")
    void bookTicketsSucceeds() {
        Event event = futureEvent(10);
        User owner = user(CUSTOMER_EMAIL);
        when(userRepository.findByEmail(CUSTOMER_EMAIL)).thenReturn(Optional.of(owner));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(event));
        when(eventRepository.decreaseAvailableSeats(10L, 2)).thenReturn(1);
        when(bookingRepository.nextBookingReferenceSequence()).thenReturn(1001L);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        BookingResponseDTO response = bookingService.bookTickets(10L, CUSTOMER_EMAIL, new BookingRequestDTO(2));

        assertThat(response.getBookingReference()).isEqualTo("SKG-BOOK-1001");
        assertThat(response.getEventName()).isEqualTo("Tech Conference");
        assertThat(response.getTickets()).isEqualTo(2);
        assertThat(response.getTotalPrice()).isEqualByComparingTo("2000.00");
        assertThat(response.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(event.getAvailableSeats()).isEqualTo(8);
    }

    @Test
    @DisplayName("Booking with fewer than one ticket is rejected")
    void bookingWithZeroTicketsIsRejected() {
        assertThatThrownBy(() -> bookingService.bookTickets(10L, CUSTOMER_EMAIL, new BookingRequestDTO(0)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one");
    }

    @Test
    @DisplayName("Booking more tickets than available seats is rejected")
    void bookingWithInsufficientSeatsIsRejected() {
        Event event = futureEvent(1);
        when(userRepository.findByEmail(CUSTOMER_EMAIL)).thenReturn(Optional.of(user(CUSTOMER_EMAIL)));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> bookingService.bookTickets(10L, CUSTOMER_EMAIL, new BookingRequestDTO(5)))
                .isInstanceOf(InsufficientSeatsException.class);
        verify(eventRepository, never()).decreaseAvailableSeats(anyLong(), anyInt());
    }

    @Test
    @DisplayName("A lost inventory race is reported as a booking conflict")
    void lostInventoryRaceIsReported() {
        Event event = futureEvent(2);
        when(userRepository.findByEmail(CUSTOMER_EMAIL)).thenReturn(Optional.of(user(CUSTOMER_EMAIL)));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(event));
        when(eventRepository.decreaseAvailableSeats(10L, 2)).thenReturn(0);

        assertThatThrownBy(() -> bookingService.bookTickets(10L, CUSTOMER_EMAIL, new BookingRequestDTO(2)))
                .isInstanceOf(InsufficientSeatsException.class);
    }

    @Test
    @DisplayName("Past events cannot be booked")
    void bookingPastEventIsRejected() {
        when(userRepository.findByEmail(CUSTOMER_EMAIL)).thenReturn(Optional.of(user(CUSTOMER_EMAIL)));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(pastEvent()));

        assertThatThrownBy(() -> bookingService.bookTickets(10L, CUSTOMER_EMAIL, new BookingRequestDTO(1)))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("Past events");
    }

    @Test
    @DisplayName("Booking an unknown event raises EventNotFoundException")
    void bookingUnknownEventThrows() {
        when(userRepository.findByEmail(CUSTOMER_EMAIL)).thenReturn(Optional.of(user(CUSTOMER_EMAIL)));
        when(eventRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookingService.bookTickets(99L, CUSTOMER_EMAIL, new BookingRequestDTO(1)))
                .isInstanceOf(EventNotFoundException.class);
    }

    @Test
    @DisplayName("Cancellation returns tickets to inventory and marks the booking cancelled")
    void cancelBookingReturnsSeats() {
        Event event = futureEvent(8);
        User owner = user(CUSTOMER_EMAIL);
        Booking saved = booking(event, owner, BookingStatus.CONFIRMED);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(saved));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(event));
        when(eventRepository.increaseAvailableSeats(10L, 2)).thenReturn(1);
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        BookingResponseDTO response = bookingService.cancelBooking(1L, CUSTOMER_EMAIL);

        assertThat(response.getStatus()).isEqualTo(BookingStatus.CANCELLED);
        assertThat(event.getAvailableSeats()).isEqualTo(10);
    }

    @Test
    @DisplayName("Only the booking owner can cancel")
    void cancelByNonOwnerIsRejected() {
        Event event = futureEvent(8);
        Booking saved = booking(event, user(CUSTOMER_EMAIL), BookingStatus.CONFIRMED);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(saved));

        assertThatThrownBy(() -> bookingService.cancelBooking(1L, OTHER_EMAIL))
                .isInstanceOf(AccessDeniedException.class);
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    @DisplayName("A booking cannot be cancelled twice")
    void doubleCancellationIsRejected() {
        Event event = futureEvent(10);
        Booking saved = booking(event, user(CUSTOMER_EMAIL), BookingStatus.CANCELLED);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(saved));

        assertThatThrownBy(() -> bookingService.cancelBooking(1L, CUSTOMER_EMAIL))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("already cancelled");
    }

    @Test
    @DisplayName("Cancellations after the event starts are rejected")
    void cancelAfterEventStartIsRejected() {
        Event event = pastEvent();
        Booking saved = booking(event, user(CUSTOMER_EMAIL), BookingStatus.CONFIRMED);
        when(bookingRepository.findById(1L)).thenReturn(Optional.of(saved));
        when(eventRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(event));

        assertThatThrownBy(() -> bookingService.cancelBooking(1L, CUSTOMER_EMAIL))
                .isInstanceOf(BookingException.class)
                .hasMessageContaining("before the event starts");
    }

    @Test
    @DisplayName("My bookings are returned newest first")
    void myBookingsAreListedForOwner() {
        Event event = futureEvent(10);
        User owner = user(CUSTOMER_EMAIL);
        when(userRepository.findByEmail(CUSTOMER_EMAIL)).thenReturn(Optional.of(owner));
        when(bookingRepository.findByUserIdOrderByBookingDateDesc(1L))
                .thenReturn(List.of(booking(event, owner, BookingStatus.CONFIRMED)));

        List<BookingResponseDTO> results = bookingService.getMyBookings(CUSTOMER_EMAIL);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getBookingReference()).isEqualTo("SKG-BOOK-1001");
    }
}
