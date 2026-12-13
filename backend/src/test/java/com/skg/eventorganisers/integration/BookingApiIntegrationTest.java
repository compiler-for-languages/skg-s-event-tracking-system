package com.skg.eventorganisers.integration;

import com.skg.eventorganisers.entity.Event;
import com.skg.eventorganisers.entity.enums.EventCategory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BookingApiIntegrationTest extends AbstractIntegrationTest {

    private Event saveEvent(String code, LocalDateTime date, int availableSeats) {
        Event event = new Event();
        event.setEventCode(code);
        event.setName("Tech Conference");
        event.setVenue("Bengaluru Convention Centre");
        event.setCategory(EventCategory.CONFERENCE);
        event.setEventDate(date);
        event.setEventTime(date.toLocalTime());
        event.setTicketPrice(new BigDecimal("1000.00"));
        event.setTotalSeats(availableSeats);
        event.setAvailableSeats(availableSeats);
        return eventRepository.save(event);
    }

    private Event futureEvent(int availableSeats) {
        return saveEvent("TECH-CONF-2026", LocalDateTime.now().plusDays(30).withNano(0), availableSeats);
    }

    private Event pastEvent() {
        return saveEvent("PAST-CONF-2025", LocalDateTime.now().minusDays(2).withNano(0), 50);
    }

    @Test
    @DisplayName("A customer can book tickets and receives a booking reference")
    void customerBooksTickets() throws Exception {
        createCustomer();
        Event event = futureEvent(10);
        String token = login(CUSTOMER_EMAIL);

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":2}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingReference", startsWith("SKG-BOOK-")))
                .andExpect(jsonPath("$.eventName").value("Tech Conference"))
                .andExpect(jsonPath("$.tickets").value(2))
                .andExpect(jsonPath("$.totalPrice").value(2000.00))
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Booking fewer than one ticket is rejected with 400")
    void bookingWithZeroTicketsIsRejected() throws Exception {
        createCustomer();
        Event event = futureEvent(10);
        String token = login(CUSTOMER_EMAIL);

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.tickets").exists());
    }

    @Test
    @DisplayName("Booking more tickets than available is rejected with 409")
    void bookingExceedingSeatsIsRejected() throws Exception {
        createCustomer();
        Event event = futureEvent(1);
        String token = login(CUSTOMER_EMAIL);

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Past events cannot be booked")
    void bookingPastEventIsRejected() throws Exception {
        createCustomer();
        Event event = pastEvent();
        String token = login(CUSTOMER_EMAIL);

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":1}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Customers can list their bookings and cancel them")
    void customerListsAndCancelsBooking() throws Exception {
        createCustomer();
        Event event = futureEvent(10);
        String token = login(CUSTOMER_EMAIL);

        String bookingJson = mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":2}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long bookingId = objectMapper.readTree(bookingJson).get("id").asLong();

        mockMvc.perform(get("/api/bookings/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].bookingReference", startsWith("SKG-BOOK-")));

        mockMvc.perform(post("/api/bookings/" + bookingId + "/cancel")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // Cancelled tickets are returned to inventory.
        mockMvc.perform(get("/api/events/" + event.getId()).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableSeats").value(10));
    }

    @Test
    @DisplayName("A booking cannot be cancelled twice")
    void doubleCancellationIsRejected() throws Exception {
        createCustomer();
        Event event = futureEvent(10);
        String token = login(CUSTOMER_EMAIL);

        Long bookingId = objectMapper.readTree(mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":1}"))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/bookings/" + bookingId + "/cancel")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/bookings/" + bookingId + "/cancel")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Only the booking owner may cancel")
    void unauthorizedCancellationIsRejected() throws Exception {
        createCustomer();
        createOtherCustomer();
        Event event = futureEvent(10);
        String ownerToken = login(CUSTOMER_EMAIL);
        String otherToken = login(OTHER_EMAIL);

        Long bookingId = objectMapper.readTree(mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":1}"))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/bookings/" + bookingId + "/cancel")
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Admin can inspect the bookings of an event")
    void adminViewsEventBookings() throws Exception {
        createAdmin();
        createCustomer();
        Event event = futureEvent(10);
        String customerToken = login(CUSTOMER_EMAIL);
        String adminToken = login(ADMIN_EMAIL);

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                        .header("Authorization", bearer(customerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tickets\":3}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/events/" + event.getId() + "/bookings")
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tickets").value(3));
    }

    @Test
    @DisplayName("Customers cannot inspect event bookings")
    void customerCannotViewEventBookings() throws Exception {
        createCustomer();
        Event event = futureEvent(10);
        String token = login(CUSTOMER_EMAIL);

        mockMvc.perform(get("/api/events/" + event.getId() + "/bookings")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
    }
}
