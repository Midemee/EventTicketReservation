package com.aramide.tickets.dto;

import com.aramide.tickets.entity.Reservation;
import com.aramide.tickets.entity.ReservationStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ReservationResponse(
        Long id,
        Long eventId,
        String customerName,
        String email,
        int numberOfTickets,
        BigDecimal unitPrice,
        BigDecimal totalAmount,
        ReservationStatus status,
        Instant createdAt
) {

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getEvent().getId(),
                reservation.getCustomerName(),
                reservation.getEmail(),
                reservation.getNumberOfTickets(),
                reservation.getUnitPrice(),
                reservation.totalAmount(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }
}
