package com.skg.eventorganisers.integration;

import com.skg.eventorganisers.dto.request.BookingRequestDTO;
import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.User;
import com.skg.eventorganisers.entity.enums.EventCategory;
import com.skg.eventorganisers.entity.enums.UserRole;
import com.skg.eventorganisers.repository.BookingRepository;
import com.skg.eventorganisers.repository.EventRepository;
import com.skg.eventorganisers.repository.UserRepository;
import com.skg.eventorganisers.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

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
 * Database-specific concurrency verification against a real PostgreSQL
 * instance (Testcontainers). The test is skipped automatically when Docker is
 * not available in the execution environment.
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class PostgresBookingConcurrencyIT {

    private static final int SEATS = 5;
    private static final int CONCURRENT_CUSTOMERS = 20;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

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
    @DisplayName("PostgreSQL never oversells the last seats under concurrent load")
    void concurrentBookingsOnPostgresNeverOversell() throws Exception {
        Event event = new Event();
        event.setEventCode("PG-LAST-SEATS");
        event.setName("Postgres Last Seats");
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
            String email = "pgracer" + i + "@example.com";
            userRepository.save(new User("Racer " + i, email,
                    passwordEncoder.encode("password123"), UserRole.CUSTOMER));
            emails.add(email);
        }

        ExecutorService executor = Executors.newFixedThreadPool(CONCURRENT_CUSTOMERS);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Object> successes = Collections.synchronizedList(new ArrayList<>());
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

        assertThat(successes).hasSize(SEATS);
        assertThat(failures).hasSize(CONCURRENT_CUSTOMERS - SEATS);

        Event reloaded = eventRepository.findById(eventId).orElseThrow();
        assertThat(reloaded.getAvailableSeats()).isZero();
    }
}
