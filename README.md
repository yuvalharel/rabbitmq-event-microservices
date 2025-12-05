# RabbitMQ Event-Driven Microservices (Producer and Consumer)

This project demonstrates a simple event driven architecture using **RabbitMQ**, **Docker**, and **Java microservices**.

There are two services:
- **Producer** – publishes `Order` events to RabbitMQ
- **Consumer** – listens to the queue, parses events, and stores them in memory


Publishing Orders:
- ** Request** - POST http://localhost:8080/orders
- ** body** - {
  "orderId": "ORD-12345",
  "numberOfItems": 2
}

RabbitMQ Management:
- http://localhost:15672
Username: guest
Password: guest

