# Microservices-Based Ordering System

A distributed microservices architecture for order management built with **Spring Boot 4.0.1**. The system leverages **Apache Kafka** for asynchronous event-driven communication between services, enabling scalable and decoupled order processing.

## Architecture Overview

The system is composed of four Maven modules:

```
Microservices (MainDep)
├── OrderDepartment      — Order management & Kafka event producer
├── InventoryDepartment  — Inventory tracking & Kafka event consumer
├── ProductDepartment    — Product catalog management
└── base                 — Shared DTOs & common library
```

### Inter-Service Communication

- **Synchronous**: `OrderDepartment` uses `WebClient` (reactive) to query `InventoryDepartment` and `ProductDepartment` for stock availability and product eligibility before placing an order.
- **Asynchronous**: `OrderDepartment` publishes `OrderEventDTO` messages to a Kafka topic (`order_default_topic`), which are consumed by `InventoryDepartment` for inventory updates.

---

## Services

### 1. OrderDepartment — `port: 8085`

Handles order CRUD operations and acts as the event producer for the Kafka pipeline.

**Key Components:**
- `OrderController` — REST endpoints for order management
- `OrderService` — Business logic with WebClient calls to Inventory & Product services
- `OrderProducer` — Publishes `OrderEventDTO` to Kafka topic
- `KafkaTopicConfig` — Auto-creates the Kafka topic on application startup

**REST Endpoints:**

| Method | Endpoint                  | Description               |
|--------|---------------------------|---------------------------|
| GET    | `/api/v1/getallorders`    | Retrieve all orders       |
| GET    | `/api/v1/order/{orderId}` | Get order by ID           |
| POST   | `/api/v1/saveOrder`       | Create a new order        |
| PUT    | `/api/v1/updateOrder`     | Update an existing order  |
| DELETE | `/api/v1/deleteorder/{orderId}` | Delete an order     |

### 2. InventoryDepartment

Manages inventory items and consumes order events from Kafka.

**Key Components:**
- `InventoryController` — REST endpoints for inventory management
- `OrderConsumer` — Kafka consumer that processes order events

### 3. ProductDepartment

Manages the product catalog.

**Key Components:**
- `ProductController` — REST endpoints for product management
- `ProductService` — Business logic for product operations

### 4. base (Shared Library)

A shared module containing cross-cutting DTOs and common classes used by all services.

---

## Kafka Integration

Apache Kafka facilitates asynchronous communication for order events.

**Configuration:**
- **Bootstrap Server**: `localhost:9092`
- **Default Topic**: `order_default_topic`
- **Partitions**: 1
- **Replicas**: 1
- **Producer Value Serializer**: `JacksonJsonSerializer` (JSON payloads)

**Flow:**
1. A new order is placed via `POST /api/v1/saveOrder`
2. `OrderService` validates inventory/availability synchronously via WebClient
3. `OrderProducer` publishes an `OrderEventDTO` message to Kafka
4. `OrderConsumer` (in InventoryDepartment) processes the event asynchronously

> A helper script `OrderDepartment/create-kafka-topic.bat` is available for manual topic creation.

---

## Tech Stack

| Technology              | Purpose                       |
|-------------------------|-------------------------------|
| Spring Boot 4.0.1       | Application framework         |
| Spring Data JPA         | Database access & ORM         |
| Spring WebFlux          | Reactive WebClient calls      |
| Apache Kafka            | Event-driven messaging        |
| MySQL / H2              | Relational databases          |
| Lombok                  | Boilerplate code reduction    |
| ModelMapper             | Object mapping (DTO ↔ Entity) |

---

## Prerequisites

- **Java 17+**
- **Maven 3.8+**
- **Apache Kafka** (running on `localhost:9092`) — [Download Kafka](https://kafka.apache.org/downloads)
- **MySQL Server** (or use H2 for in-memory testing)

---

## Setup & Running

### 1. Clone the Repository

```bash
git clone https://github.com/sankamaduwantha/Microservices-Based-Ordering-System.git
cd Microservices-Based-Ordering-System
```

### 2. Configure Databases

Each service uses MySQL by default. Update credentials in each service's `application.properties`:

| Service            | Database         | Port |
|--------------------|------------------|------|
| OrderDepartment    | `orderDep`       | 8085 |
| InventoryDepartment | `inventoryDep` (default) | — |
| ProductDepartment   | `productDep` (default)   | — |

### 3. Start Kafka

```bash
# Start Zookeeper
zookeeper-server-start.bat config/zookeeper.properties

# Start Kafka broker
kafka-server-start.bat config/server.properties
```

### 4. Build the Project

```bash
mvn clean install -DskipTests
```

### 5. Run Services

Run each service in a separate terminal:

```bash
# Base module (shared library — built, not run directly)
# Order Department
mvn spring-boot:run -pl OrderDepartment

# Inventory Department
mvn spring-boot:run -pl InventoryDepartment

# Product Department
mvn spring-boot:run -pl ProductDepartment
```

---

## Project Structure

```
pom.xml                          # Parent Maven POM (multi-module)
.gitignore
README.md
base/                            # Shared library module
  pom.xml
  src/main/java/com/base/base/
    BaseApplication.java
    dto/OrderEventDTO.java

OrderDepartment/                 # Order management service
  pom.xml
  create-kafka-topic.bat
  src/main/java/org/example/orderdepartment/
    OrderDepartmentApplication.java
    config/KafkaTopicConfig.java
    config/WebClientConfig.java
    controller/OrderController.java
    dto/OrderDto.java
    service/OrderService.java
    kafka/OrderProducer.java
    model/OrderModel.java
    repo/OrderRepo.java
    common/
  src/main/resources/application.properties

InventoryDepartment/             # Inventory management service
  pom.xml
  src/main/java/org/example/inventorydepartment/
    InventoryDepartmentApplication.java
    controller/InventoryController.java
    dto/Dto.java
    kafka/OrderConsumer.java
    model/InventoryModel.java
    repo/InventoryRepo.java
    service/InventoryService.java

ProductDepartment/               # Product catalog service
  pom.xml
  src/main/java/org/example/productdepartment/
    ProductDepartmentApplication.java
    controller/ProductController.java
    dto/ProductDto.java
    model/ProductModel.java
    repo/ProductRepo.java
    service/ProductService.java
```

---



