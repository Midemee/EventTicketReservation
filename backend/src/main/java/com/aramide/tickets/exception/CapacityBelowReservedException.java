package com.aramide.tickets.exception;

public class CapacityBelowReservedException extends RuntimeException {

    public CapacityBelowReservedException(int requestedCapacity, long ticketsReserved) {
        super("Capacity cannot be " + requestedCapacity + " because "
                + ticketsReserved + " tickets are already reserved");
    }
}
