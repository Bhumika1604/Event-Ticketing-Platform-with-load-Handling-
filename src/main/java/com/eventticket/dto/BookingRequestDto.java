package com.eventticket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BookingRequestDto {

    @NotNull(message = "Event is required")
    private Long eventId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Minimum 1 ticket required")
    @Max(value = 10, message = "Maximum 10 tickets allowed per booking")
    private Integer quantity;
}
