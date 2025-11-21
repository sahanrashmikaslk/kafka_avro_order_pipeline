package com.orders.consumer.service;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.DoubleAdder;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.orders.avro.Order;
import com.orders.consumer.dto.DlqEntry;
import com.orders.consumer.dto.StatsResponse;

@Service
public class OrderStatisticsService {

    private final AtomicLong processedCount = new AtomicLong();
    private final DoubleAdder priceSum = new DoubleAdder();
    private final AtomicLong dlqCount = new AtomicLong();
    private final Deque<DlqEntry> recentDlqEntries = new ArrayDeque<>();
    private final int dlqWindowSize;

    public OrderStatisticsService(@Value("${app.consumer.dlq-tracking-size:10}") int dlqWindowSize) {
        this.dlqWindowSize = dlqWindowSize;
    }

    public void recordProcessed(Order order) {
        processedCount.incrementAndGet();
        priceSum.add(order.getPrice());
    }

    public void recordDlq(Order order, String reason) {
        dlqCount.incrementAndGet();
        DlqEntry entry = new DlqEntry(
                order.getOrderId().toString(),
                order.getProduct().toString(),
                order.getPrice(),
                reason,
                Instant.now()
        );
        synchronized (recentDlqEntries) {
            recentDlqEntries.addFirst(entry);
            while (recentDlqEntries.size() > dlqWindowSize) {
                recentDlqEntries.removeLast();
            }
        }
    }

    public StatsResponse currentStats() {
        long processed = processedCount.get();
        double sum = priceSum.sum();
        double average = processed == 0 ? 0.0 : sum / processed;
        return new StatsResponse(processed, sum, average, dlqCount.get());
    }

    public List<DlqEntry> recentDlqEntries() {
        synchronized (recentDlqEntries) {
            return List.copyOf(recentDlqEntries);
        }
    }
}
