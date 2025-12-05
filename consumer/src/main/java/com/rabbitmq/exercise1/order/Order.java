package com.rabbitmq.exercise1.order;

import com.rabbitmq.exercise1.order.dto.GetOrder;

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
    private BigDecimal shippingCost;

    public Order(GetOrder getOrder) {
        this.orderId = getOrder.getOrderId();
        this.customerId = getOrder.getCustomerId();
        this.orderDate = getOrder.getOrderDate();
        this.items = getOrder.getItems();
        this.totalAmount = getOrder.getTotalAmount();
        this.currency = getOrder.getCurrency();
        this.status = getOrder.getStatus();
        this.shippingCost = getOrder.getTotalAmount().multiply(BigDecimal.valueOf(0.02));
    }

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

    public BigDecimal getShippingCost() {
        return shippingCost;
    }

    public void setShippingCost(BigDecimal shippingCost) {
        this.shippingCost = shippingCost;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerId='" + customerId + '\'' +
                ", orderDate=" + orderDate +
                ", items=" + items +
                ", totalAmount=" + totalAmount +
                ", currency='" + currency + '\'' +
                ", status='" + status + '\'' +
                ", shippingCost=" + shippingCost +
                '}';
    }
}
