package com.rabbitmq.exercise1.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class OrderFactory {

    public Order createOrder(String orderId, int numberOfItems) {
        Random random = new Random();

        String customerId = "CUST-" + (10000 + random.nextInt(90000));
        LocalDateTime orderDate = LocalDateTime.now();

        List<Item> items = new ArrayList<>();
        for (int i = 0; i < numberOfItems; i++) {
            String paddedDigit = String.format("%03d", i+1);
            String itemId = "ITEM-" + paddedDigit;
            int quantity = random.nextInt(10) + 1;
            BigDecimal price = BigDecimal.valueOf(1 + random.nextDouble(199))
                    .setScale(2, RoundingMode.HALF_UP);

            Item item = new Item(itemId, quantity, price);
            items.add(item);
        }


        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Item item : items) {
            BigDecimal price = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(price);
        }

        String[] currencies = {"USD", "EUR", "ILS", "JPY", "GBP"};
        String currency = currencies[random.nextInt(currencies.length)];

        String status = "new";
        return new Order(orderId, customerId,orderDate, items, totalAmount, currency, status);
    }
}
