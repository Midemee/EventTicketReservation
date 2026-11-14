package com.aramide.tickets.kafka;

import com.aramide.tickets.KafkaTestConfig;
import com.aramide.tickets.PostgresTestConfig;
import com.aramide.tickets.dto.ReservationRequest;
import com.aramide.tickets.dto.ReservationResponse;
import com.aramide.tickets.entity.Event;
import com.aramide.tickets.repository.EventRepository;
import com.aramide.tickets.repository.SalesSummaryRepository;
import com.aramide.tickets.service.ReservationService;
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
class SalesSummaryConsumerTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SalesSummaryRepository salesSummaryRepository;

    @Test
    void bookingsAndCancellations_updateTheSalesSummary() {
        Event event = saveEvent(new BigDecimal("2500.00"));

        reservationService.reserve(event.getId(), request(3));
        ReservationResponse second = reservationService.reserve(event.getId(), request(2));
        reservationService.cancel(second.id());

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(salesSummaryRepository.findById(event.getId()))
                        .hasValueSatisfying(summary -> {
                            assertThat(summary.getTicketsSold()).isEqualTo(3);
                            assertThat(summary.getRevenue()).isEqualByComparingTo("7500.00");
                        }));
    }

    @Test
    void revenueUsesThePriceAtBookingTime_notTheCurrentPrice() {
        Event event = saveEvent(new BigDecimal("1000.00"));
        reservationService.reserve(event.getId(), request(2));

        event.setTicketPrice(new BigDecimal("9999.00"));
        eventRepository.save(event);

        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                assertThat(salesSummaryRepository.findById(event.getId()))
                        .hasValueSatisfying(summary ->
                                assertThat(summary.getRevenue()).isEqualByComparingTo("2000.00")));
    }

    private Event saveEvent(BigDecimal price) {
        Event event = new Event();
        event.setName("Kafka Test Gig");
        event.setVenue("Test Hall");
        event.setEventDate(Instant.now().plus(Duration.ofDays(10)));
        event.setCapacity(50);
        event.setTicketPrice(price);
        return eventRepository.save(event);
    }

    private ReservationRequest request(int tickets) {
        return new ReservationRequest("Ada Lovelace", "ada@example.com", tickets);
    }
}
