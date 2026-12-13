package com.skg.eventorganisers.integration;

import com.skg.eventorganisers.dto.request.BookingRequestDTO;
import com.skg.eventorganisers.dto.response.BookingResponseDTO;
import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.User;
import com.skg.eventorganisers.entity.enums.EventCategory;
import com.skg.eventorganisers.entity.enums.UserRole;
import com.skg.eventorganisers.exception.InsufficientSeatsException;
import com.skg.eventorganisers.repository.BookingRepository;
import com.skg.eventorganisers.repository.EventRepository;
import com.skg.eventorganisers.repository.UserRepository;
import com.skg.eventorganisers.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that concurrent bookings can never oversell the available seat
 * inventory. The scenario mirrors the classic case of several customers racing
 * for the last tickets of the same event.
 */
@SpringBootTest
@ActiveProfiles("test")
class BookingConcurrencyIntegrationTest {

    private static final int SEATS = 5;
    private static final int CONCURRENT_CUSTOMERS = 20;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        bookingRepository.deleteAll();
        eventRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Concurrent bookings for the last seats never oversell the event")
    void concurrentBookingsCannotOversell() throws Exception {
        Event event = new Event();
        event.setEventCode("LAST-SEATS-2026");
        event.setName("Last Seats Show");
        event.setVenue("Main Hall");
        event.setCategory(EventCategory.CONCERT);
        event.setEventDate(LocalDateTime.now().plusDays(7).withNano(0));
        event.setEventTime(event.getEventDate().toLocalTime());
        event.setTicketPrice(new BigDecimal("250.00"));
        event.setTotalSeats(SEATS);
        event.setAvailableSeats(SEATS);
        event = eventRepository.save(event);
        final Long eventId = event.getId();

        List<String> emails = new ArrayList<>();
        for (int i = 0; i < CONCURRENT_CUSTOMERS; i++) {
            String email = "racer" + i + "@example.com";
            User user = new User("Racer " + i, email, passwordEncoder.encode("password123"), UserRole.CUSTOMER);
            userRepository.save(user);
            emails.add(email);
        }

        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_CUSTOMERS);
        CountDownLatch startGate = new CountDownLatch(1);
        List<BookingResponseDTO> successes = Collections.synchronizedList(new ArrayList<>());
        List<Exception> failures = Collections.synchronizedList(new ArrayList<>());

        for (String email : emails) {
            executor.submit(() -> {
                try {
                    startGate.await();
                    successes.add(bookingService.bookTickets(eventId, email, new BookingRequestDTO(1)));
                } catch (Exception ex) {
                    failures.add(ex);
                }
            });
        }

        startGate.countDown();
        executor.shutdown();
        assertThat(executor.awaitTermination(60, TimeUnit.SECONDS)).isTrue();

        // Exactly the available inventory may succeed; the rest must fail cleanly.
        assertThat(successes).hasSize(SEATS);
        assertThat(failures).hasSize(CONCURRENT_CUSTOMERS - SEATS);
        assertThat(failures).allMatch(InsufficientSeatsException.class::isInstance);

        Event reloaded = eventRepository.findById(eventId).orElseThrow();
        assertThat(reloaded.getAvailableSeats()).isZero();
        assertThat(bookingRepository.findByEventIdOrderByBookingDateDesc(eventId)).hasSize(SEATS);
    }
}
