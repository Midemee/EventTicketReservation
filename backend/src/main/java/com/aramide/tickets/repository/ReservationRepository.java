package com.aramide.tickets.repository;

import com.aramide.tickets.entity.Reservation;
import com.aramide.tickets.entity.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** SELECT ... FOR UPDATE: two simultaneous cancels of the same reservation run one after the other. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reservation r where r.id = :id")
    Optional<Reservation> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            select coalesce(sum(r.numberOfTickets), 0L)
            from Reservation r
            where r.event.id = :eventId and r.status = :status
            """)
    long sumTicketsByEventIdAndStatus(@Param("eventId") Long eventId,
                                      @Param("status") ReservationStatus status);

    @Query("""
            select r.event.id as eventId, sum(r.numberOfTickets) as ticketsReserved
            from Reservation r
            where r.status = com.aramide.tickets.entity.ReservationStatus.RESERVED
            group by r.event.id
            """)
    List<ReservedCount> sumReservedForAllEvents();

    boolean existsByEventId(Long eventId);

    interface ReservedCount {
        Long getEventId();

        Long getTicketsReserved();
    }
}
