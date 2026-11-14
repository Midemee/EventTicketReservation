package com.aramide.tickets.repository;

import com.aramide.tickets.entity.SalesSummary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesSummaryRepository extends JpaRepository<SalesSummary, Long> {
    // findById(eventId) and findAll() from JpaRepository
}