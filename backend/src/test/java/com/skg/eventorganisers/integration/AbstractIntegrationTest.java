package com.skg.eventorganisers.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skg.eventorganisers.entity.User;
import com.skg.eventorganisers.entity.enums.UserRole;
import com.skg.eventorganisers.repository.BookingRepository;
import com.skg.eventorganisers.repository.EventRepository;
import com.skg.eventorganisers.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Shared bootstrap for API integration tests: clean database, helper users and
 * a login helper that exercises the real authentication flow.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    protected static final String ADMIN_EMAIL = "admin@example.com";
    protected static final String CUSTOMER_EMAIL = "customer@example.com";
    protected static final String OTHER_EMAIL = "other@example.com";
    protected static final String RAW_PASSWORD = "Password@123";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected UserRepository userRepository;

    @Autowired
    protected EventRepository eventRepository;

    @Autowired
    protected BookingRepository bookingRepository;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @BeforeEach
    void resetDatabase() {
        bookingRepository.deleteAll();
        eventRepository.deleteAll();
        userRepository.deleteAll();
    }

    protected User createAdmin() {
        return userRepository.save(new User("Admin User", ADMIN_EMAIL,
                passwordEncoder.encode(RAW_PASSWORD), UserRole.ADMIN));
    }

    protected User createCustomer() {
        return userRepository.save(new User("Sample Customer", CUSTOMER_EMAIL,
                passwordEncoder.encode(RAW_PASSWORD), UserRole.CUSTOMER));
    }

    protected User createOtherCustomer() {
        return userRepository.save(new User("Other Customer", OTHER_EMAIL,
                passwordEncoder.encode(RAW_PASSWORD), UserRole.CUSTOMER));
    }

    protected String login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + RAW_PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    protected String bearer(String token) {
        return "Bearer " + token;
    }
}
