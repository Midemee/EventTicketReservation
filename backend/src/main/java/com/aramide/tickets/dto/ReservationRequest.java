package com.aramide.tickets.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Body of POST /api/events/{id}/reservations.
 * The "max 5 tickets" rule is NOT here on purpose: it is a business rule, so it lives in
 * ReservationService (one place, covered by tests). This class only checks the shape of the input.
 */
public record ReservationRequest(

        @NotBlank(message = "customerName is required")
        @Size(max = 255, message = "customerName must be at most 255 characters")
        String customerName,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        @Size(max = 255, message = "email must be at most 255 characters")
        String email,

        @NotNull(message = "numberOfTickets is required")
        @Positive(message = "numberOfTickets must be at least 1")
        Integer numberOfTickets
) {
}
