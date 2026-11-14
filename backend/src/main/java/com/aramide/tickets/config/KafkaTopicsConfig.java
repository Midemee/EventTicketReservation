package com.aramide.tickets.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    public static final String RESERVATION_CREATED = "reservation.created";
    public static final String RESERVATION_CANCELLED = "reservation.cancelled";

    @Bean
    NewTopic reservationCreatedTopic() {
        return TopicBuilder.name(RESERVATION_CREATED).partitions(1).replicas(1).build();
    }

    @Bean
    NewTopic reservationCancelledTopic() {
        return TopicBuilder.name(RESERVATION_CANCELLED).partitions(1).replicas(1).build();
    }
}
