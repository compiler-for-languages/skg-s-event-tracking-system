package com.skg.eventorganisers.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthFlowIntegrationTest extends AbstractIntegrationTest {

    @Test
    @DisplayName("Registration creates a customer account")
    void registerCreatesAccount() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"New Customer","email":"new.customer@example.com","password":"Password@123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new.customer@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("Duplicate email registration is rejected with 409")
    void duplicateRegistrationIsRejected() throws Exception {
        createCustomer();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Sample Customer","email":"customer@example.com","password":"Password@123"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Registration with an invalid payload is rejected with 400 and field errors")
    void invalidRegistrationIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"\",\"email\":\"not-an-email\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", notNullValue()));
    }

    @Test
    @DisplayName("Login returns a bearer token and the profile")
    void loginReturnsToken() throws Exception {
        createCustomer();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"customer@example.com","password":"Password@123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("customer@example.com"));
    }

    @Test
    @DisplayName("Login with a wrong password is rejected with 401")
    void wrongPasswordIsRejected() throws Exception {
        createCustomer();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"customer@example.com","password":"WrongPass@123"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("The profile endpoint requires authentication")
    void profileRequiresToken() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("The profile endpoint returns the authenticated user")
    void profileReturnsUser() throws Exception {
        createCustomer();
        String token = login(CUSTOMER_EMAIL);

        mockMvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("customer@example.com"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }
}
