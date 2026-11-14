package com.aramide.tickets.repository;

import com.aramide.tickets.entity.SalesSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface SalesSummaryRepository extends JpaRepository<SalesSummary, Long> {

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
