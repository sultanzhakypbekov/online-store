# OnlineStoreSystem

A console-based online store application developed using Java Core.

## Technologies

- Java 27
- Maven
- Java Collections Framework
- Object-Oriented Programming
- Generics
- Java Stream API
- BigDecimal
- Java Time API

## Project Structure

The project follows a layered architecture:

```text
src/
└── main/
    └── java/
        └── com/sultanzhakypbekov/onlinestore/
            ├── model/
            ├── repository/
            ├── service/
            └── Main.java
```

### Model
Contains domain entities:
- Product
- Customer
- Order
- OrderItem
- OrderStatus

### Repository
Responsible for in-memory data storage and CRUD operations.

- Generic BaseRepository
- ProductRepository
- CustomerRepository
- OrderRepository

### Service
Contains application business logic.

- ProductService — product availability and inventory management.
- OrderService — order creation, cancellation, item management and customer order retrieval.

## Features

- Product and customer management
- Generic repository implementation
- Order creation and cancellation
- Inventory management
- Stock availability validation
- Adding and removing products from orders
- Order status management
- Stock rollback when an operation fails
- Order total calculation

## Storage

The application currently uses in-memory storage based on Java Collections.

Data is not persisted between application runs.

## Getting Started

### Requirements

- JDK 27 or later
- Maven

### Running the application

Clone the repository:

```bash
git clone https://github.com/YOUR_USERNAME/OnlineStoreSystem.git
```

Navigate to the project directory:

```bash
cd OnlineStoreSystem
```

Compile the project:

```bash
mvn clean package
```

Run the application:

```bash
java -cp target/classes com.sultanzhakypbekov.onlinestore.Main
```

## Future Improvements

The project is planned to evolve into a full backend application with:

- Spring Boot
- PostgreSQL
- Hibernate / Spring Data JPA
- REST API
- DTO and MapStruct
- Bean Validation
- JUnit and Mockito