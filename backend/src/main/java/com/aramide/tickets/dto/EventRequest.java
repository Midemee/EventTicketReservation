package com.aramide.tickets.dto;

import com.aramide.tickets.entity.Event;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record EventRequest(

        @NotBlank(message = "name is required")
        @Size(max = 255, message = "name must be at most 255 characters")
        String name,

        @NotBlank(message = "venue is required")
        @Size(max = 255, message = "venue must be at most 255 characters")
        String venue,

        @NotNull(message = "eventDate is required")
        @Future(message = "eventDate must be in the future")
        Instant eventDate,

        @NotNull(message = "capacity is required")
        @Positive(message = "capacity must be greater than 0")
        Integer capacity,

        @NotNull(message = "ticketPrice is required")
        @DecimalMin(value = "0.00", message = "ticketPrice must not be negative")
        @Digits(integer = 8, fraction = 2, message = "ticketPrice must have at most 8 digits and 2 decimal places")
        BigDecimal ticketPrice
) {

    public Event applyTo(Event event) {
        event.setName(name.trim());
        event.setVenue(venue.trim());
        event.setEventDate(eventDate);
        event.setCapacity(capacity);
        event.setTicketPrice(ticketPrice);
        return event;
    }
}
