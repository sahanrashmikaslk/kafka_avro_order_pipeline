package com.orders.consumer.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.orders.consumer.dto.DlqEntry;
import com.orders.consumer.dto.StatsResponse;
import com.orders.consumer.service.OrderStatisticsService;

@RestController
@RequestMapping("/api")
public class StatsController {

    private final OrderStatisticsService orderStatisticsService;

    public StatsController(OrderStatisticsService orderStatisticsService) {
        this.orderStatisticsService = orderStatisticsService;
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        return orderStatisticsService.currentStats();
    }

    @GetMapping("/dlq")
    public List<DlqEntry> dlqEntries() {
        return orderStatisticsService.recentDlqEntries();
    }
}
