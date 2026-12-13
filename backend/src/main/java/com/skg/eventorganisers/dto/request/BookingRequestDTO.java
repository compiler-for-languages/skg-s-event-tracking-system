package com.skg.eventorganisers.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookingRequestDTO {

    @NotNull(message = "Ticket count is required")
    @Min(value = 1, message = "Ticket count must be at least one")
    private Integer tickets;

    public BookingRequestDTO() {
    }

    public BookingRequestDTO(Integer tickets) {
        this.tickets = tickets;
    }

    public Integer getTickets() {
        return tickets;
    }

    public void setTickets(Integer tickets) {
        this.tickets = tickets;
    }
}
