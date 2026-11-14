package com.aramide.tickets.service;

import com.aramide.tickets.PostgresTestConfig;
import com.aramide.tickets.dto.ReservationRequest;
import com.aramide.tickets.dto.ReservationResponse;
import com.aramide.tickets.entity.Event;
import com.aramide.tickets.entity.ReservationStatus;
import com.aramide.tickets.exception.MaxTicketsExceededException;
import com.aramide.tickets.exception.NotEnoughSeatsException;
import com.aramide.tickets.exception.PastEventException;
import com.aramide.tickets.exception.ReservationAlreadyCancelledException;
import com.aramide.tickets.repository.EventRepository;
import com.aramide.tickets.repository.ReservationRepository;
import com.aramide.tickets.repository.SalesSummaryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PostgresTestConfig.class)
class ReservationServiceTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private SalesSummaryRepository salesSummaryRepository;

    @BeforeEach
    void cleanDatabase() {
        reservationRepository.deleteAll();
        salesSummaryRepository.deleteAll();
        eventRepository.deleteAll();
    }

    @Test
    void concurrentBookingsForTheLastSeat_onlyOneSucceeds() throws Exception {
        Event event = saveEvent(1, Instant.now().plus(Duration.ofDays(10)));
        int threads = 8;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGun = new CountDownLatch(1);
        List<Future<ReservationResponse>> results = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            ReservationRequest request = request(1);
            results.add(pool.submit(() -> {
                startGun.await();
                return reservationService.reserve(event.getId(), request);
            }));
        }
        startGun.countDown();

        int succeeded = 0;
        int rejected = 0;
        for (Future<ReservationResponse> result : results) {
            try {
                result.get(30, TimeUnit.SECONDS);
                succeeded++;
            } catch (java.util.concurrent.ExecutionException e) {
                assertThat(e.getCause()).isInstanceOf(NotEnoughSeatsException.class);
                rejected++;
            }
        }
        pool.shutdown();

        assertThat(succeeded).isEqualTo(1);
        assertThat(rejected).isEqualTo(threads - 1);
        assertThat(reservedTickets(event)).isEqualTo(1);
    }

    @Test
    void bookingMoreThanSeatsLeft_isRejected() {
        Event event = saveEvent(6, Instant.now().plus(Duration.ofDays(10)));
        reservationService.reserve(event.getId(), request(5));

        assertThatThrownBy(() -> reservationService.reserve(event.getId(), request(2)))
                .isInstanceOf(NotEnoughSeatsException.class)
                .hasMessageContaining("only 1 seats left");

        assertThat(reservedTickets(event)).isEqualTo(5);
    }

    @Test
    void bookingMoreThanFiveTickets_isRejected() {
        Event event = saveEvent(100, Instant.now().plus(Duration.ofDays(10)));

        assertThatThrownBy(() -> reservationService.reserve(event.getId(), request(6)))
                .isInstanceOf(MaxTicketsExceededException.class);

        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    void bookingAPastEvent_isRejected() {
        Event event = saveEvent(100, Instant.now().minus(Duration.ofDays(1)));

        assertThatThrownBy(() -> reservationService.reserve(event.getId(), request(1)))
                .isInstanceOf(PastEventException.class);

        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    void cancel_freesTheSeats_andCannotBeDoneTwice() {
        Event event = saveEvent(5, Instant.now().plus(Duration.ofDays(10)));
        ReservationResponse booked = reservationService.reserve(event.getId(), request(5));
        assertThat(reservedTickets(event)).isEqualTo(5); // sold out

        ReservationResponse cancelled = reservationService.cancel(booked.id());

        assertThat(cancelled.status()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(reservedTickets(event)).isZero(); // seats are free again
        assertThatThrownBy(() -> reservationService.cancel(booked.id()))
                .isInstanceOf(ReservationAlreadyCancelledException.class);
    }

    // ---------- helpers ----------

    private Event saveEvent(int capacity, Instant date) {
        Event event = new Event();
        event.setName("Test Concert");
        event.setVenue("Test Hall");
        event.setEventDate(date);
        event.setCapacity(capacity);
        event.setTicketPrice(new BigDecimal("2500.00"));
        return eventRepository.save(event);
    }

    private ReservationRequest request(int tickets) {
        return new ReservationRequest("Ada Lovelace", "ada@example.com", tickets);
    }

    private long reservedTickets(Event event) {
        return reservationRepository.sumTicketsByEventIdAndStatus(event.getId(), ReservationStatus.RESERVED);
    }
}
