package com.skg.eventorganisers.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class AddSeatsRequestDTO {

    @NotNull(message = "Seat count is required")
    @Min(value = 1, message = "Seat count must be at least one")
    private Integer seats;

    public AddSeatsRequestDTO() {
    }

    public AddSeatsRequestDTO(Integer seats) {
        this.seats = seats;
    }

    public Integer getSeats() {
        return seats;
    }

    public void setSeats(Integer seats) {
        this.seats = seats;
    }
}
