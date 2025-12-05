package com.rabbitmq.exercise1;

import com.rabbitmq.exercise1.broker.OrderEventConsumer;
import com.rabbitmq.exercise1.repository.OrderRepository;

public class Consumer {
    public static void main(String[] args) throws Exception {

        OrderRepository repository = new OrderRepository();

        OrderEventConsumer consumer = new OrderEventConsumer(repository);

        new Thread(() -> {
            try {
                consumer.startListening();
            } catch (Exception e) {}
        }).start();

        ConsumerApi api = new ConsumerApi(repository);
        api.start();

        System.out.println("Consumer is running");
    }

}


