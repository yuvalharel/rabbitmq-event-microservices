package com.rabbitmq.exercise1.broker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.exercise1.order.Order;

import static com.rabbitmq.exercise1.Producer.EXCHANGE_NAME;

public class OrderEventPublisher {

    public static void publish(Order order) throws Exception {
        final ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        ConnectionFactory factory = new ConnectionFactory();
        String host = System.getenv("RABBIT_HOST");
        if (host == null || host.isEmpty()) {
            host = "rabbitmq";
        }

        factory.setHost(host);
        factory.setUsername("guest");
        factory.setPassword("guest");

        try (Connection connection = factory.newConnection();
        Channel channel = connection.createChannel()) {

            String messageJson = objectMapper.writeValueAsString(order);

            channel.basicPublish(EXCHANGE_NAME, "", null, messageJson.getBytes());
            System.out.println("Published message to exchange: " + EXCHANGE_NAME + " : " + messageJson);
        } catch (Exception e) {
        System.out.println("PUBLISH ERROR:");
        e.printStackTrace();
        throw new RuntimeException("Error publishing order: " + e.getMessage(), e);
    }

}
}
