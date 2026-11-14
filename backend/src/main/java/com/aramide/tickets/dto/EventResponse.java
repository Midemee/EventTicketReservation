package com.aramide.tickets.dto;

import com.aramide.tickets.entity.Event;

import java.math.BigDecimal;
import java.time.Instant;

public record EventResponse(
        Long id,
        String name,
        String venue,
        Instant eventDate,
        int capacity,
        BigDecimal ticketPrice,
        int seatsLeft,
        boolean past,
        Instant createdAt
) {

    public static EventResponse from(Event event, long ticketsSold) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getVenue(),
                event.getEventDate(),
                event.getCapacity(),
                event.getTicketPrice(),
                event.seatsLeft(ticketsSold),
                event.isPast(),
                event.getCreatedAt()
        );
    }
}
