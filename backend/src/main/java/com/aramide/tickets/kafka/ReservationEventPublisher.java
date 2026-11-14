package com.aramide.tickets.kafka;

import com.aramide.tickets.config.KafkaTopicsConfig;
import com.aramide.tickets.entity.Reservation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationEventPublisher {

    private final KafkaTemplate<String, ReservationEventMessage> kafkaTemplate;

    public void publishCreated(Reservation reservation) {
        sendAfterCommit(KafkaTopicsConfig.RESERVATION_CREATED, ReservationEventMessage.from(reservation));
    }

    public void publishCancelled(Reservation reservation) {
        sendAfterCommit(KafkaTopicsConfig.RESERVATION_CANCELLED, ReservationEventMessage.from(reservation));
    }

    private void sendAfterCommit(String topic, ReservationEventMessage message) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                send(topic, message);
            }
        });
    }

    private void send(String topic, ReservationEventMessage message) {
        String key = String.valueOf(message.eventId());
        try {
            kafkaTemplate.send(topic, key, message).whenComplete((result, error) -> {
                if (error != null) {
                    log.error("Failed to publish {} for reservation {}", topic, message.reservationId(), error);
                }
            });
        } catch (Exception e) {
            log.error("Failed to publish {} for reservation {}", topic, message.reservationId(), e);
        }
    }
}
