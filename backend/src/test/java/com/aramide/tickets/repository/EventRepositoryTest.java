package com.aramide.tickets.repository;

import com.aramide.tickets.PostgresTestConfig;
import com.aramide.tickets.entity.Event;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(PostgresTestConfig.class)
class EventRepositoryTest {

    @Autowired
    private EventRepository eventRepository;

    private Event newEvent(int capacity) {
        Event event = new Event();
        event.setName("Lagos Jazz Night");
        event.setVenue("Terra Kulture");
        event.setEventDate(Instant.now().plus(7, ChronoUnit.DAYS));
        event.setCapacity(capacity);
        event.setTicketPrice(new BigDecimal("15000.00"));
        return event;
    }

    @Test
    void save_assignsIdAndCreatedAt() {
        Event saved = eventRepository.saveAndFlush(newEvent(100));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(eventRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void findByIdForUpdate_returnsEventWhenItExists() {
        Event saved = eventRepository.saveAndFlush(newEvent(50));

        Optional<Event> locked = eventRepository.findByIdForUpdate(saved.getId());

        assertThat(locked).isPresent();
        assertThat(locked.get().getCapacity()).isEqualTo(50);
    }

    @Test
    void findByIdForUpdate_returnsEmptyWhenEventDoesNotExist() {
        assertThat(eventRepository.findByIdForUpdate(999_999L)).isEmpty();
    }

    @Test
    void database_rejectsZeroCapacity() {
        assertThatThrownBy(() -> eventRepository.saveAndFlush(newEvent(0)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}