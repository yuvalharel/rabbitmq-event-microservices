    package com.rabbitmq.exercise1;

    import com.rabbitmq.client.Channel;
    import com.rabbitmq.client.Connection;
    import com.rabbitmq.client.ConnectionFactory;
    import com.rabbitmq.exercise1.createOrder.CreateOrderHandler;
    import com.sun.net.httpserver.HttpServer;

    import java.io.IOException;
    import java.net.InetSocketAddress;

    public class Producer {
        public static final String EXCHANGE_NAME= "orders.exchange";

        public static void main( String[] args ) {
            try {
                initializeRabbitMQ();
            } catch (Exception e) {
                System.out.println("Failed to initialize RabbitMQ: " + e.getMessage());
                e.printStackTrace();
                return;
            }

            try {
                HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
                server.createContext("/create-order",  new CreateOrderHandler());
                server.setExecutor(null);
                server.start();
                System.out.println("Server started");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private static void initializeRabbitMQ() throws Exception {
            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost(System.getenv("RABBIT_HOST"));
            factory.setUsername("guest");
            factory.setPassword("guest");

            int retries = 10;

            while (retries > 0) {
                try (Connection connection = factory.newConnection();
                     Channel channel = connection.createChannel()) {

                    channel.exchangeDeclare(EXCHANGE_NAME, "fanout", true);
                    System.out.println("Exchange '" + EXCHANGE_NAME + "' declared successfully");
                    return;

                } catch (Exception e) {
                    System.out.println("RabbitMQ not ready yet... retrying");
                    retries--;
                    Thread.sleep(2000);
                }
            }

            throw new Exception("Could not connect to RabbitMQ after retries");
        }

    }
