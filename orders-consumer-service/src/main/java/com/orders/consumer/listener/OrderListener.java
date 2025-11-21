package com.orders.consumer.listener;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import com.orders.avro.Order;
import com.orders.consumer.service.OrderStatisticsService;
import com.orders.consumer.util.OrderAvroParser;

@Component
public class OrderListener {

    private static final Logger log = LoggerFactory.getLogger(OrderListener.class);
    private static final String SIMULATED_FAILURE_PRODUCT = "FAIL";

    private final OrderStatisticsService orderStatisticsService;

    public OrderListener(OrderStatisticsService orderStatisticsService) {
        this.orderStatisticsService = orderStatisticsService;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.orders}",
            groupId = "${app.kafka.consumer-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeOrder(ConsumerRecord<String, byte[]> record) {
        Order order = OrderAvroParser.fromBytes(record.value());

        if (SIMULATED_FAILURE_PRODUCT.equalsIgnoreCase(order.getProduct().toString())) {
            log.warn("Simulated transient failure for order {}", order.getOrderId());
            throw new IllegalStateException("Simulated processing failure");
        }

        orderStatisticsService.recordProcessed(order);
        log.info("Processed order {} with price {}", order.getOrderId(), order.getPrice());
    }

    @KafkaListener(
            topics = "${app.kafka.topic.dlq}",
            groupId = "${app.kafka.dlq-monitor-group}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeDlq(ConsumerRecord<String, byte[]> record) {
        Order order = OrderAvroParser.fromBytes(record.value());
        String reason = extractDlqReason(record);
        orderStatisticsService.recordDlq(order, reason);
        log.error("Order {} moved to DLQ. Reason: {}", order.getOrderId(), reason);
    }

    private String extractDlqReason(ConsumerRecord<String, byte[]> record) {
        Header exceptionHeader = record.headers().lastHeader(KafkaHeaders.DLT_EXCEPTION_MESSAGE);
        if (exceptionHeader != null) {
            return new String(exceptionHeader.value(), StandardCharsets.UTF_8);
        }
        return "Unknown";
    }
}
