package com.aramide.tickets.service;

import com.aramide.tickets.dto.SalesSummaryResponse;
import com.aramide.tickets.repository.SalesSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesSummaryService {

    private final SalesSummaryRepository salesSummaryRepository;

    @Transactional(readOnly = true)
    public List<SalesSummaryResponse> findAll() {
        return salesSummaryRepository.findAllWithEventName();
    }
}
