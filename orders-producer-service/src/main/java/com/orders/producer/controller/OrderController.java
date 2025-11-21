package com.orders.producer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.orders.producer.dto.OrderRequest;
import com.orders.producer.dto.OrderResponse;
import com.orders.producer.service.OrderProducerService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderProducerService orderProducerService;

    public OrderController(OrderProducerService orderProducerService) {
        this.orderProducerService = orderProducerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OrderResponse createOrder(@Validated @RequestBody OrderRequest request) {
        return orderProducerService.sendOrder(request);
    }

    @GetMapping("/recent")
    public List<OrderResponse> recentOrders() {
        return orderProducerService.getRecentOrders();
    }
}
