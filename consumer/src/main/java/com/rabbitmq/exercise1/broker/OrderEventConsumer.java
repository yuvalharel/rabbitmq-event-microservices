package com.rabbitmq.exercise1.broker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;
import com.rabbitmq.exercise1.order.Order;
import com.rabbitmq.exercise1.order.dto.GetOrder;
import com.rabbitmq.exercise1.repository.OrderRepository;

public class OrderEventConsumer {
    private static final String QUEUE_NAME = "orders";
    private static final String EXCHANGE_NAME = "orders.exchange";
    private final ObjectMapper objectMapper;
    private final OrderRepository repository;

    public OrderEventConsumer(OrderRepository repository) {
        this.repository = repository;

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public void startListening() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        String host = System.getenv("RABBIT_HOST");
        if (host == null || host.isEmpty()) {
            host = "rabbitmq";
        }

        factory.setHost(host);
        factory.setUsername("guest");
        factory.setPassword("guest");

        Connection connection = null;
        Channel channel = null;

        int retries = 10;
        while (retries > 0) {
            try {
                System.out.println("Trying to connect to RabbitMQ (" + retries + " attempts left)");
                connection = factory.newConnection();
                channel = connection.createChannel();
                break;
            } catch (Exception e) {
                System.out.println("RabbitMQ not ready yet, retrying");
                retries--;
                Thread.sleep(2000);
            }
        }

        if (connection == null || channel == null) {
            throw new RuntimeException("Failed to connect to RabbitMQ after multiple attempts");
        }

        final Channel finalChannel = channel;

        finalChannel.queueDeclare(QUEUE_NAME, true, false, false, null);
        finalChannel.queueBind(QUEUE_NAME, EXCHANGE_NAME, "");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody());

            try {
                GetOrder getOrder = objectMapper.readValue(message, GetOrder.class);

                if ("new".equalsIgnoreCase(getOrder.getStatus())) {
                    Order order = new Order(getOrder);
                    repository.save(order);
                    System.out.println("Received and saved order: " + order);
                } else {
                    System.out.println("Ignored order with status: " + getOrder.getStatus());
                }
                finalChannel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);

            } catch (Exception e) {
                System.err.println("Failed to process message: " + e.getMessage());
                finalChannel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, false);
            }
        };

        finalChannel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {});
    }

}
