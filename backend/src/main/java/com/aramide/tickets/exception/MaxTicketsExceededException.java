package com.aramide.tickets.exception;

public class MaxTicketsExceededException extends RuntimeException {

    public MaxTicketsExceededException(int requested, int max) {
        super("A reservation can have at most " + max + " tickets, but " + requested + " were requested");
    }
}
