package com.aramide.tickets.service;

import com.aramide.tickets.dto.ReservationRequest;
import com.aramide.tickets.dto.ReservationResponse;
import com.aramide.tickets.entity.Event;
import com.aramide.tickets.entity.Reservation;
import com.aramide.tickets.entity.ReservationStatus;
import com.aramide.tickets.exception.EventNotFoundException;
import com.aramide.tickets.exception.MaxTicketsExceededException;
import com.aramide.tickets.exception.NotEnoughSeatsException;
import com.aramide.tickets.exception.PastEventException;
import com.aramide.tickets.exception.ReservationAlreadyCancelledException;
import com.aramide.tickets.exception.ReservationNotFoundException;
import com.aramide.tickets.kafka.ReservationEventPublisher;
import com.aramide.tickets.repository.EventRepository;
import com.aramide.tickets.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    public static final int MAX_TICKETS_PER_RESERVATION = 5;

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationEventPublisher eventPublisher;

    @Transactional
    public ReservationResponse reserve(Long eventId, ReservationRequest request) {
        int requested = request.numberOfTickets();
        if (requested > MAX_TICKETS_PER_RESERVATION) {
            throw new MaxTicketsExceededException(requested, MAX_TICKETS_PER_RESERVATION);
        }

        Event event = eventRepository.findByIdForUpdate(eventId)
                .orElseThrow(() -> new EventNotFoundException(eventId));

        if (event.isPast()) {
            throw new PastEventException(eventId);
        }

        long reserved = reservationRepository.sumTicketsByEventIdAndStatus(eventId, ReservationStatus.RESERVED);
        int seatsLeft = event.seatsLeft(reserved);
        if (requested > seatsLeft) {
            throw new NotEnoughSeatsException(eventId, requested, seatsLeft);
        }

        Reservation reservation = new Reservation();
        reservation.setEvent(event);
        reservation.setCustomerName(request.customerName().trim());
        reservation.setEmail(request.email().trim());
        reservation.setNumberOfTickets(requested);
        reservation.setUnitPrice(event.getTicketPrice());

        Reservation saved = reservationRepository.save(reservation);
        eventPublisher.publishCreated(saved); // actually sent after commit
        return ReservationResponse.from(saved);
    }

    @Transactional
    public ReservationResponse cancel(Long reservationId) {
        Reservation reservation = reservationRepository.findByIdForUpdate(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));

        if (reservation.isCancelled()) {
            throw new ReservationAlreadyCancelledException(reservationId);
        }

        reservation.cancel();
        eventPublisher.publishCancelled(reservation); // actually sent after commit
        return ReservationResponse.from(reservation);
    }
}
