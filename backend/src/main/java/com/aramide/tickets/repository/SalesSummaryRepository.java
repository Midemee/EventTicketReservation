package com.aramide.tickets.repository;

import com.aramide.tickets.dto.SalesSummaryResponse;
import com.aramide.tickets.entity.SalesSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface SalesSummaryRepository extends JpaRepository<SalesSummary, Long> {

    @Query("""
            SELECT new com.aramide.tickets.dto.SalesSummaryResponse(
                s.eventId, e.name, s.ticketsSold, s.revenue, s.updatedAt)
            FROM SalesSummary s JOIN Event e ON e.id = s.eventId
            ORDER BY e.eventDate
            """)
    List<SalesSummaryResponse> findAllWithEventName();

    @Modifying
    @Query(value = """
            INSERT INTO sales_summary (event_id, tickets_sold, revenue, updated_at)
            VALUES (:eventId, :tickets, :amount, now())
            ON CONFLICT (event_id) DO UPDATE
            SET tickets_sold = sales_summary.tickets_sold + EXCLUDED.tickets_sold,
                revenue      = sales_summary.revenue + EXCLUDED.revenue,
                updated_at   = now()
            """, nativeQuery = true)
    void applyChange(@Param("eventId") Long eventId,
                     @Param("tickets") int tickets,
                     @Param("amount") BigDecimal amount);
}
