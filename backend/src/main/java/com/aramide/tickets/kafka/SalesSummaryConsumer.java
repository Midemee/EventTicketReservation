package com.aramide.tickets.kafka;

import com.aramide.tickets.config.KafkaTopicsConfig;
import com.aramide.tickets.repository.SalesSummaryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SalesSummaryConsumer {

    private final SalesSummaryRepository salesSummaryRepository;

    @Transactional
    @KafkaListener(topics = {KafkaTopicsConfig.RESERVATION_CREATED, KafkaTopicsConfig.RESERVATION_CANCELLED})
    public void onReservationEvent(@Payload ReservationEventMessage message,
                                   @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        boolean cancelled = KafkaTopicsConfig.RESERVATION_CANCELLED.equals(topic);
        int tickets = cancelled ? -message.numberOfTickets() : message.numberOfTickets();

        salesSummaryRepository.applyChange(
                message.eventId(),
                tickets,
                cancelled ? message.amount().negate() : message.amount());

        log.info("Sales summary updated from {}: event {}, {} tickets", topic, message.eventId(), tickets);
    }
}
