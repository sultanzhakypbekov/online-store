package com.sultanzhakypbekov.onlinestore;

import com.sultanzhakypbekov.onlinestore.model.*;
import com.sultanzhakypbekov.onlinestore.repository.CustomerRepository;
import com.sultanzhakypbekov.onlinestore.repository.OrderRepository;
import com.sultanzhakypbekov.onlinestore.repository.ProductRepository;
import com.sultanzhakypbekov.onlinestore.service.OrderService;
import com.sultanzhakypbekov.onlinestore.service.ProductService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Repositories
        ProductRepository productRepository = new ProductRepository();
        CustomerRepository customerRepository = new CustomerRepository();
        OrderRepository orderRepository = new OrderRepository();

        // Services
        ProductService productService = new ProductService(productRepository);

        OrderService orderService = new OrderService(
                orderRepository,
                customerRepository,
                productRepository,
                productService
        );

        // Customers
        Customer customer1 = new Customer(1, "Alex", "alex@mail.com");
        Customer customer2 = new Customer(2, "John", "john@mail.com");

        customerRepository.save(customer1);
        customerRepository.save(customer2);

        // Products
        Product keyboard = new Product(
                1, "Keyboard", "Electronics",
                new BigDecimal("100"), 20
        );

        Product mouse = new Product(
                2, "Mouse", "Electronics",
                new BigDecimal("50"), 20
        );

        productRepository.save(keyboard);
        productRepository.save(mouse);

        // Orders
        Order order1 = new Order(
                1, customer1,
                List.of(new OrderItem(keyboard, 2)),
                LocalDateTime.now(), OrderStatus.NEW
        );

        Order order2 = new Order(
                2, customer1,
                List.of(new OrderItem(mouse, 1)),
                LocalDateTime.now(), OrderStatus.NEW
        );

        Order order3 = new Order(
                3, customer2,
                List.of(new OrderItem(keyboard, 1)),
                LocalDateTime.now(), OrderStatus.NEW
        );

        orderRepository.save(order1);
        orderRepository.save(order2);
        orderRepository.save(order3);
    }
}