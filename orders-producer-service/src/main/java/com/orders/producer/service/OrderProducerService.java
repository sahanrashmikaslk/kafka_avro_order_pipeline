package com.orders.producer.service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.orders.avro.Order;
import com.orders.producer.dto.OrderRequest;
import com.orders.producer.dto.OrderResponse;
import com.orders.producer.util.OrderAvroConverter;

@Service
public class OrderProducerService {

    private final KafkaTemplate<String, byte[]> kafkaTemplate;
    private final String topicName;
    private final Deque<OrderResponse> recentOrders = new ArrayDeque<>();
    private final int maxRecentOrders;

    public OrderProducerService(KafkaTemplate<String, byte[]> kafkaTemplate,
                                @Value("${app.kafka.topic.orders}") String topicName,
                                @Value("${app.producer.recent-size:10}") int maxRecentOrders) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
        this.maxRecentOrders = maxRecentOrders;
    }

    public OrderResponse sendOrder(OrderRequest request) {
        Order order = Order.newBuilder()
                .setOrderId(request.getOrderId())
                .setProduct(request.getProduct())
                .setPrice((float) request.getPrice())
                .build();

        byte[] payload = OrderAvroConverter.toBytes(order);
        kafkaTemplate.send(topicName, request.getOrderId(), payload);

        OrderResponse response = new OrderResponse(request.getOrderId(), request.getProduct(), request.getPrice());
        synchronized (recentOrders) {
            recentOrders.addFirst(response);
            while (recentOrders.size() > maxRecentOrders) {
                recentOrders.removeLast();
            }
        }
        return response;
    }

    public List<OrderResponse> getRecentOrders() {
        synchronized (recentOrders) {
            return List.copyOf(recentOrders);
        }
    }
}
