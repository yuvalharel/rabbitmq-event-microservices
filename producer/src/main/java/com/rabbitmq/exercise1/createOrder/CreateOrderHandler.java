package com.rabbitmq.exercise1.createOrder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.exercise1.broker.OrderEventPublisher;
import com.rabbitmq.exercise1.order.Order;
import com.rabbitmq.exercise1.order.OrderFactory;
import com.rabbitmq.exercise1.order.dto.CreateOrder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class CreateOrderHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        OrderFactory orderFactory = new OrderFactory();

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            String msg = "Request type must be post";

            exchange.getResponseHeaders().add("Content-Type", "text/plain");
            sendError(exchange, 405, msg);

            return;
        }

        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        InputStream body = exchange.getRequestBody();

        CreateOrder createOrder;

        try{
            createOrder = mapper.readValue(body, CreateOrder.class);

            if (createOrder.getOrderId() == null) {
                throw new IllegalArgumentException("Order id is required");
            }

            if (!createOrder.getOrderId().matches("ORD-[0-9]+")){
                throw new IllegalArgumentException("Order id must pattern ORD-<numbers>");
            }

            if (createOrder.getNumberOfItems() <= 0) {
                throw new IllegalArgumentException("Number of Items must be greater than 0");
            }

            if (ProducerOrderRegistry.exists(createOrder.getOrderId())){
                sendError(exchange, 409, "Order with the id:" + createOrder.getOrderId() + "already exists");
                return;
            }

        } catch (Exception e){
            String errMsg = "Invalid JSON: " + e.getMessage();
            sendError(exchange, 400, errMsg);
            return;
        }

        try {
            Order order = orderFactory.createOrder(createOrder.getOrderId(), createOrder.getNumberOfItems());
            OrderEventPublisher.publish(order);
            ProducerOrderRegistry.addOrder(order.getOrderId());
            String response = mapper.writeValueAsString(order);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        } catch (Exception e) {
            String errMsg = "Error creating order: " + e.getMessage();
            sendError(exchange, 500, errMsg);
        }

    }

    private void sendError(HttpExchange exchange, int status, String msg) throws IOException {
        byte[] errMsg = msg.getBytes();
        exchange.sendResponseHeaders(status, errMsg.length);

        OutputStream os = exchange.getResponseBody();
        os.write(msg.getBytes());
        os.close();
    }
}
