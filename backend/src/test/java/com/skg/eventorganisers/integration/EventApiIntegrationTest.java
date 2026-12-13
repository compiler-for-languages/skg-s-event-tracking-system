package com.skg.eventorganisers.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EventApiIntegrationTest extends AbstractIntegrationTest {

    private String futureDate() {
        return LocalDateTime.now().plusDays(30).withNano(0)
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    private String eventJson(String code) {
        return eventJson(code, "CONFERENCE");
    }

    private String eventJson(String code, String category) {
        return """
                {"eventCode":"%s","name":"Tech Conference","description":"Annual technology conference",
                 "venue":"Bengaluru Convention Centre","category":"%s","eventDate":"%s",
                 "ticketPrice":999.00,"totalSeats":200}
                """.formatted(code, category, futureDate());
    }

    @Test
    @DisplayName("Admin can create an event")
    void adminCreatesEvent() throws Exception {
        createAdmin();
        String token = login(ADMIN_EMAIL);

        mockMvc.perform(post("/api/events")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("TECH-CONF-2026")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventCode").value("TECH-CONF-2026"))
                .andExpect(jsonPath("$.availableSeats").value(200))
                .andExpect(jsonPath("$.status").value("UPCOMING"));
    }

    @Test
    @DisplayName("Customers cannot create events")
    void customerCannotCreateEvent() throws Exception {
        createCustomer();
        String token = login(CUSTOMER_EMAIL);

        mockMvc.perform(post("/api/events")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("TECH-CONF-2026")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Duplicate event codes are rejected with 409")
    void duplicateEventCodeIsRejected() throws Exception {
        createAdmin();
        String token = login(ADMIN_EMAIL);

        mockMvc.perform(post("/api/events")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("TECH-CONF-2026")))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/events")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("TECH-CONF-2026")))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Authenticated users can browse, search and inspect events")
    void browseSearchAndGetEvent() throws Exception {
        createAdmin();
        createCustomer();
        String adminToken = login(ADMIN_EMAIL);
        String customerToken = login(CUSTOMER_EMAIL);

        String id = mockMvc.perform(post("/api/events")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("TECH-CONF-2026")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long eventId = objectMapper.readTree(id).get("id").asLong();

        mockMvc.perform(get("/api/events")
                        .header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Tech Conference"));

        mockMvc.perform(get("/api/events/search")
                        .param("name", "tech")
                        .param("category", "CONFERENCE")
                        .param("venue", "bengaluru")
                        .header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/events/" + eventId)
                        .header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventCode").value("TECH-CONF-2026"));
    }

    @Test
    @DisplayName("Admin can update, add seats and delete an event")
    void adminManagesEventLifecycle() throws Exception {
        createAdmin();
        String token = login(ADMIN_EMAIL);

        Long eventId = objectMapper.readTree(mockMvc.perform(post("/api/events")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("TECH-CONF-2026")))
                .andReturn().getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/events/" + eventId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson("TECH-CONF-2026").replace("Tech Conference", "Tech Conference 2026")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tech Conference 2026"));

        mockMvc.perform(post("/api/events/" + eventId + "/add-seats")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seats\":50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSeats").value(250))
                .andExpect(jsonPath("$.availableSeats").value(250));

        mockMvc.perform(delete("/api/events/" + eventId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Seeded event categories (CULTURAL, LITERARY, FOOD, RELIGIOUS) are supported")
    void seededCategoriesAreSupported() throws Exception {
        createAdmin();
        createCustomer();
        String adminToken = login(ADMIN_EMAIL);
        String customerToken = login(CUSTOMER_EMAIL);

        String[] seededCategories = {"CULTURAL", "LITERARY", "FOOD", "RELIGIOUS"};
        for (int i = 0; i < seededCategories.length; i++) {
            mockMvc.perform(post("/api/events")
                            .header("Authorization", bearer(adminToken))
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(eventJson("SEED-CAT-" + i, seededCategories[i])))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.category").value(seededCategories[i]));
        }

        mockMvc.perform(get("/api/events")
                        .header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(seededCategories.length));

        mockMvc.perform(get("/api/events/search")
                        .param("category", "CULTURAL")
                        .header("Authorization", bearer(customerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("Event endpoints require authentication")
    void eventEndpointsRequireAuth() throws Exception {
        mockMvc.perform(get("/api/events")).andExpect(status().isUnauthorized());
    }
}
