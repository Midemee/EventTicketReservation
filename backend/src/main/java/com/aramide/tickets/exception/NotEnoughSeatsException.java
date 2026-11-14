package com.aramide.tickets.exception;

public class NotEnoughSeatsException extends RuntimeException {

    public NotEnoughSeatsException(Long eventId, int requested, int seatsLeft) {
        super("Cannot reserve " + requested + " tickets for event " + eventId
                + ": only " + seatsLeft + " seats left");
    }
}
