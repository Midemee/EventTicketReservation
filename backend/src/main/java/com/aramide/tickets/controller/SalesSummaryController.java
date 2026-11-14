package com.aramide.tickets.controller;

import com.aramide.tickets.dto.SalesSummaryResponse;
import com.aramide.tickets.service.SalesSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sales-summary")
@RequiredArgsConstructor
public class SalesSummaryController {

    private final SalesSummaryService salesSummaryService;

    @GetMapping
    public List<SalesSummaryResponse> findAll() {
        return salesSummaryService.findAll();
    }
}
