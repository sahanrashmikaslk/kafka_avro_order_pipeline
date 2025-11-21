package com.orders.consumer.dto;

public class StatsResponse {

    private long processedCount;
    private double totalPrice;
    private double averagePrice;
    private long dlqCount;

    public StatsResponse() {
    }

    public StatsResponse(long processedCount, double totalPrice, double averagePrice, long dlqCount) {
        this.processedCount = processedCount;
        this.totalPrice = totalPrice;
        this.averagePrice = averagePrice;
        this.dlqCount = dlqCount;
    }

    public long getProcessedCount() {
        return processedCount;
    }

    public void setProcessedCount(long processedCount) {
        this.processedCount = processedCount;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public double getAveragePrice() {
        return averagePrice;
    }

    public void setAveragePrice(double averagePrice) {
        this.averagePrice = averagePrice;
    }

    public long getDlqCount() {
        return dlqCount;
    }

    public void setDlqCount(long dlqCount) {
        this.dlqCount = dlqCount;
    }
}
