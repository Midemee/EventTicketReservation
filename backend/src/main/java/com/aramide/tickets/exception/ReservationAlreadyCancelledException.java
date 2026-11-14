package com.aramide.tickets.exception;

public class ReservationAlreadyCancelledException extends RuntimeException {

    public ReservationAlreadyCancelledException(Long id) {
        super("Reservation with id " + id + " is already cancelled");
    }
}
