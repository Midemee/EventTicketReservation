package com.aramide.tickets.kafka;

import com.aramide.tickets.entity.Reservation;

import java.math.BigDecimal;
import java.time.Instant;

public record ReservationEventMessage(
        Long reservationId,
        Long eventId,
        int numberOfTickets,
        BigDecimal amount,
        Instant occurredAt
) {

    public static ReservationEventMessage from(Reservation reservation) {
        return new ReservationEventMessage(
                reservation.getId(),
                reservation.getEvent().getId(),
                reservation.getNumberOfTickets(),
                reservation.totalAmount(),
                Instant.now()
        );
    }
}
