package com.aramide.tickets.service;

import com.aramide.tickets.KafkaTestConfig;
import com.aramide.tickets.PostgresTestConfig;
import com.aramide.tickets.dto.ReservationRequest;
import com.aramide.tickets.dto.SalesSummaryResponse;
import com.aramide.tickets.entity.Event;
import com.aramide.tickets.repository.EventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@Import({PostgresTestConfig.class, KafkaTestConfig.class})
class SalesSummaryServiceTest {

    @Autowired
    private SalesSummaryService salesSummaryService;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private EventRepository eventRepository;

    @Test
    void findAll_returnsSummaryWithEventName() {
        Event event = new Event();
        event.setName("Summary Test Concert");
        event.setVenue("Test Hall");
        event.setEventDate(Instant.now().plus(Duration.ofDays(10)));
        event.setCapacity(50);
        event.setTicketPrice(new BigDecimal("1500.00"));
        Event saved = eventRepository.save(event);

        reservationService.reserve(saved.getId(), new ReservationRequest("Ada Lovelace", "ada@example.com", 4));

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(salesSummaryService.findAll())
                        .filteredOn(summary -> summary.eventId().equals(saved.getId()))
                        .singleElement()
                        .satisfies(summary -> {
                            assertThat(summary.eventName()).isEqualTo("Summary Test Concert");
                            assertThat(summary.ticketsSold()).isEqualTo(4);
                            assertThat(summary.revenue()).isEqualByComparingTo("6000.00");
                        }));
    }
}
