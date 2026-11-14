package com.aramide.tickets.service;

import com.aramide.tickets.dto.EventRequest;
import com.aramide.tickets.dto.EventResponse;
import com.aramide.tickets.entity.Event;
import com.aramide.tickets.entity.ReservationStatus;
import com.aramide.tickets.exception.CapacityBelowReservedException;
import com.aramide.tickets.exception.EventHasReservationsException;
import com.aramide.tickets.exception.EventNotFoundException;
import com.aramide.tickets.repository.EventRepository;
import com.aramide.tickets.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public EventResponse create(EventRequest request) {
        Event saved = eventRepository.save(request.applyTo(new Event()));
        return EventResponse.from(saved, 0);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAll() {
        Map<Long, Long> reservedByEvent = reservationRepository.sumReservedForAllEvents().stream()
                .collect(Collectors.toMap(ReservationRepository.ReservedCount::getEventId,
                        ReservationRepository.ReservedCount::getTicketsReserved));

        return eventRepository.findAll(Sort.by("eventDate")).stream()
                .map(event -> EventResponse.from(event, reservedByEvent.getOrDefault(event.getId(), 0L)))
                .toList();
    }

    @Transactional(readOnly = true)
    public EventResponse findById(Long id) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        return EventResponse.from(event, reservedTickets(id));
    }

    @Transactional
    public EventResponse update(Long id, EventRequest request) {
        Event event = eventRepository.findByIdForUpdate(id).orElseThrow(() -> new EventNotFoundException(id));

        long reserved = reservedTickets(id);
        if (request.capacity() < reserved) {
            throw new CapacityBelowReservedException(request.capacity(), reserved);
        }

        request.applyTo(event);
        return EventResponse.from(event, reserved);
    }

    @Transactional
    public void delete(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new EventNotFoundException(id);
        }
        if (reservationRepository.existsByEventId(id)) {
            throw new EventHasReservationsException(id);
        }
        eventRepository.deleteById(id);
    }

    private long reservedTickets(Long eventId) {
        return reservationRepository.sumTicketsByEventIdAndStatus(eventId, ReservationStatus.RESERVED);
    }
}
