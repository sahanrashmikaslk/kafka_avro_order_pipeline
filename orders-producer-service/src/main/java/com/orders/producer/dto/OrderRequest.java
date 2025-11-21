package com.orders.producer.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;

public class OrderRequest {

    @NotBlank
    private String orderId;

    @NotBlank
    private String product;

    @DecimalMin(value = "0.0", inclusive = false)
    private double price;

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
