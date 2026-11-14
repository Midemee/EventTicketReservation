package com.aramide.tickets.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

class EventTest {

    private Event eventWith(int capacity, Instant date) {
        Event event = new Event();
        event.setCapacity(capacity);
        event.setEventDate(date);
        return event;
    }

    @Test
    void seatsLeft_subtractsTicketsSoldFromCapacity() {
        Event event = eventWith(100, Instant.now().plus(1, ChronoUnit.DAYS));

        assertThat(event.seatsLeft(0)).isEqualTo(100);
        assertThat(event.seatsLeft(98)).isEqualTo(2);
        assertThat(event.seatsLeft(100)).isZero();
    }

    @Test
    void seatsLeft_neverGoesNegative() {
        Event event = eventWith(10, Instant.now().plus(1, ChronoUnit.DAYS));

        assertThat(event.seatsLeft(12)).isZero();
    }

    @Test
    void isPast_trueForPastDate_falseForFutureDate() {
        assertThat(eventWith(10, Instant.now().minus(1, ChronoUnit.HOURS)).isPast()).isTrue();
        assertThat(eventWith(10, Instant.now().plus(1, ChronoUnit.HOURS)).isPast()).isFalse();
    }
}