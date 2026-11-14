package com.aramide.tickets.exception;

/** Thrown when deleting an event that still has reservations. Mapped to 409 Conflict. */
public class EventHasReservationsException extends RuntimeException {

    public EventHasReservationsException(Long id) {
        super("Event with id " + id + " has reservations and cannot be deleted");
    }
}
