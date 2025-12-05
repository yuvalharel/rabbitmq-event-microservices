package com.rabbitmq.exercise1.createOrder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class ProducerOrderRegistry {
    private static final Set<String> existingOrders =  new HashSet<>();

    public static Boolean exists(String orderId) {
        return existingOrders.contains(orderId);
    }

    public static void addOrder(String orderId) {
        existingOrders.add(orderId);
    }
}
