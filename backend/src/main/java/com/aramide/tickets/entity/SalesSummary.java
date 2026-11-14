package com.aramide.tickets.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "sales_summary")
@Getter
@NoArgsConstructor
public class SalesSummary {

    @Id
    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "tickets_sold", nullable = false)
    private int ticketsSold;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal revenue = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}