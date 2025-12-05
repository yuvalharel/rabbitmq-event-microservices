package com.rabbitmq.exercise1.repository;

import com.rabbitmq.exercise1.order.Order;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class OrderRepository {
    private final Map<String, Order> orderMap = new ConcurrentHashMap<>();

    public void save(Order order) {
        orderMap.put(order.getOrderId(), order);
    }

    public Order getOrderById(String orderId) {
        return orderMap.get(orderId);
    }
}
