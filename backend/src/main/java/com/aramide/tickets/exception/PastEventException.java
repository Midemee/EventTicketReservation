package com.aramide.tickets.exception;

public class PastEventException extends RuntimeException {

    public PastEventException(Long eventId) {
        super("Event with id " + eventId + " has already taken place");
    }
}
