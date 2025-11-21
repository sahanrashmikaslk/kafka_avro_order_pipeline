package com.orders.consumer.dto;

import java.time.Instant;

public class DlqEntry {

    private String orderId;
    private String product;
    private double price;
    private String reason;
    private Instant timestamp;

    public DlqEntry() {
    }

    public DlqEntry(String orderId, String product, double price, String reason, Instant timestamp) {
        this.orderId = orderId;
        this.product = product;
        this.price = price;
        this.reason = reason;
        this.timestamp = timestamp;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
