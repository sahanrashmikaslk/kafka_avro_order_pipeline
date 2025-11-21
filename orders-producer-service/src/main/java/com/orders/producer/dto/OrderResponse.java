package com.orders.producer.dto;

public class OrderResponse {

    private String orderId;
    private String product;
    private double price;

    public OrderResponse() {
    }

    public OrderResponse(String orderId, String product, double price) {
        this.orderId = orderId;
        this.product = product;
        this.price = price;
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
}
