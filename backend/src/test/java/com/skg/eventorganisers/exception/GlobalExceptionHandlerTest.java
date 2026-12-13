package com.skg.eventorganisers.exception;

import com.skg.eventorganisers.dto.response.ApiResponseDTO;
import com.skg.eventorganisers.exception.support.ThrowawayController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies the HTTP status mapping and response envelope of the centralised
 * exception handler using a throwaway controller that rethrows each exception.
 */
class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ThrowawayController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ApiResponseDTO bodyOf(MvcResult result) throws Exception {
        com.fasterxml.jackson.databind.ObjectMapper mapper = com.fasterxml.jackson.databind.json.JsonMapper.builder()
                .addModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .build();
        return mapper.readValue(result.getResponse().getContentAsString(), ApiResponseDTO.class);
    }

    @Test
    @DisplayName("Resource not found maps to 404 with a JSON envelope")
    void resourceNotFoundMapsTo404() throws Exception {
        MvcResult result = mockMvc.perform(get("/throw/not-found"))
                .andExpect(status().isNotFound())
                .andReturn();

        ApiResponseDTO body = bodyOf(result);
        assertThat(body.getStatus()).isEqualTo(404);
        assertThat(body.getMessage()).contains("not found");
    }

    @Test
    @DisplayName("Insufficient seats maps to 409")
    void insufficientSeatsMapsTo409() throws Exception {
        MvcResult result = mockMvc.perform(get("/throw/insufficient-seats"))
                .andExpect(status().isConflict())
                .andReturn();

        assertThat(bodyOf(result).getStatus()).isEqualTo(409);
    }

    @Test
    @DisplayName("Booking conflict maps to 409")
    void bookingExceptionMapsTo409() throws Exception {
        MvcResult result = mockMvc.perform(get("/throw/booking"))
                .andExpect(status().isConflict())
                .andReturn();

        assertThat(bodyOf(result).getMessage()).contains("conflict");
    }

    @Test
    @DisplayName("Illegal arguments map to 400")
    void illegalArgumentMapsTo400() throws Exception {
        MvcResult result = mockMvc.perform(get("/throw/illegal-argument"))
                .andExpect(status().isBadRequest())
                .andReturn();

        assertThat(bodyOf(result).getStatus()).isEqualTo(400);
    }

    @Test
    @DisplayName("Access denied maps to 403")
    void accessDeniedMapsTo403() throws Exception {
        MvcResult result = mockMvc.perform(get("/throw/access-denied"))
                .andExpect(status().isForbidden())
                .andReturn();

        assertThat(bodyOf(result).getStatus()).isEqualTo(403);
    }

    @Test
    @DisplayName("Unexpected errors map to 500 without leaking internals")
    void unexpectedErrorMapsTo500() throws Exception {
        MvcResult result = mockMvc.perform(get("/throw/runtime"))
                .andExpect(status().isInternalServerError())
                .andReturn();

        ApiResponseDTO body = bodyOf(result);
        assertThat(body.getStatus()).isEqualTo(500);
        assertThat(body.getMessage()).doesNotContain("boom-internal-detail");
    }
}
