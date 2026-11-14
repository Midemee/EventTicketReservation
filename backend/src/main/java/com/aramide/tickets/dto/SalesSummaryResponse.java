package com.aramide.tickets.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record SalesSummaryResponse(
        Long eventId,
        String eventName,
        int ticketsSold,
        BigDecimal revenue,
        Instant updatedAt
) {
}
