package com.rabbitmq.exercise1.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Order {
    private String orderId;
    private String customerId;
    private LocalDateTime orderDate;
    private List<Item> items;
    private BigDecimal totalAmount;
    private String currency;
    private String status;

    public Order(String orderId, String customerId, LocalDateTime orderDate, List<Item> items, BigDecimal totalAmount, String currency, String status) {
        this.totalAmount = totalAmount;
        this.items = items;
        this.orderDate = orderDate;
        this.customerId = customerId;
        this.orderId = orderId;
        this.currency = currency;
        this.status = status;
    }

    public Order() {}

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
