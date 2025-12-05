package com.rabbitmq.exercise1;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.exercise1.order.Order;
import com.rabbitmq.exercise1.repository.OrderRepository;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ConsumerApi {

    private final OrderRepository repository;

    public ConsumerApi(OrderRepository repository) {
        this.repository = repository;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8081), 0);

        server.createContext("/order-details", this::handleOrderDetails);

        server.setExecutor(null);
        server.start();
        System.out.println("API is running on port 8081");
    }

    private void handleOrderDetails(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String query = exchange.getRequestURI().getQuery(); // orderId=123
        if (query == null || !query.startsWith("orderId=")) {
            sendJson(exchange, 400, "{\"error\":\"Missing orderId parameter\"}");
            return;
        }

        String orderId = query.split("=")[1];

        Order order = repository.getOrderById(orderId);
        if (order == null) {
            sendJson(exchange, 404, "{\"error\":\"Order not found\"}");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        String json = mapper.writeValueAsString(order);


        sendJson(exchange, 200, json);
    }

    private void sendJson(HttpExchange exchange, int code, String body) throws IOException {
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(code, body.length());
        OutputStream os = exchange.getResponseBody();
        os.write(body.getBytes());
        os.close();
    }
}
