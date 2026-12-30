package com.sultanzhakypbekov.onlinestore.service;

import com.sultanzhakypbekov.onlinestore.model.*;
import com.sultanzhakypbekov.onlinestore.repository.CustomerRepository;
import com.sultanzhakypbekov.onlinestore.repository.OrderRepository;
import com.sultanzhakypbekov.onlinestore.repository.ProductRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository,
                        ProductRepository productRepository, ProductService productService) {

        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.productService = productService;
    }

    public boolean createOrder(int orderId, int customerId, List<OrderItem> items) {

        if (orderId <= 0 || items == null || items.isEmpty()) {
            return false;
        }

        Customer customer = customerRepository.findById(customerId);

        if (customer == null) {
            return false;
        }

        Set<Integer> productIds = new HashSet<>();

        for (OrderItem item : items) {
            if (item == null || item.getProduct() == null) {
                return false;
            }

            int productId = item.getProduct().getId();

            if (!productIds.add(productId)) {
                return false;
            }

            if (!productService.checkAvailability(productId, item.getQuantity())) {
                return false;
            }
        }

        Order order;

        try {
            order = new Order(orderId, customer, items, LocalDateTime.now(), OrderStatus.NEW);
        } catch (IllegalArgumentException e) {
            return false;
        }

        if (!orderRepository.save(order)) {
            return false;
        }

        // Rollback
        List<OrderItem> successfullyDecreasedItems = new ArrayList<>();

        for (OrderItem item : items) {
            int productId = item.getProduct().getId();
            int quantity = item.getQuantity();

            if (!productService.decreaseQuantity(productId, quantity)) {

                for (OrderItem decreasedItem : successfullyDecreasedItems) {
                    productService.increaseQuantity(
                            decreasedItem.getProduct().getId(),
                            decreasedItem.getQuantity()
                    );
                }

                orderRepository.deleteById(orderId);
                return false;
            }

            successfullyDecreasedItems.add(item);
        }

        return true;
    }

    public boolean cancelOrder(int orderId) {

        if (orderId <= 0) {
            return false;
        }

        Order order = orderRepository.findById(orderId);

        if (order == null) {
            return false;
        }

        OrderStatus orderStatus = order.getOrderStatus();

        if (orderStatus == OrderStatus.SHIPPED || orderStatus == OrderStatus.DELIVERED || orderStatus == OrderStatus.CANCELLED) {
            return false;
        }

        List<OrderItem> items = order.getOrderItems();
        List<OrderItem> successfullyIncreasedItems = new ArrayList<>();

        for (OrderItem item : items) {
            int productId = item.getProduct().getId();
            int quantity = item.getQuantity();

            if (!productService.increaseQuantity(productId, quantity)) {

                for (OrderItem increasedItem : successfullyIncreasedItems) {
                    productService.decreaseQuantity(
                            increasedItem.getProduct().getId(),
                            increasedItem.getQuantity()
                    );
                }

                return false;
            }

            successfullyIncreasedItems.add(item);
        }

        try {
            order.updateStatus(OrderStatus.CANCELLED);
        } catch (IllegalStateException e) {

            for (OrderItem item : successfullyIncreasedItems) {
                productService.decreaseQuantity(
                        item.getProduct().getId(),
                        item.getQuantity()
                );
            }

            return false;
        }

        return true;
    }

    public boolean addItemToOrder(int orderId, OrderItem item) {

        if (orderId <= 0 || item == null) {
            return false;
        }

        Order order = orderRepository.findById(orderId);

        if (order == null) {
            return false;
        }

        OrderStatus orderStatus = order.getOrderStatus();

        if (orderStatus == OrderStatus.SHIPPED || orderStatus == OrderStatus.DELIVERED || orderStatus == OrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "cannot add products to shipped, delivered or cancelled order"
            );
        }

        Product product = item.getProduct();
        int quantity = item.getQuantity();
        int productId = product.getId();

        if (!productService.decreaseQuantity(productId, quantity)) {
            return false;
        }

        try {
            order.addItem(product, quantity);
            return true;
        } catch (RuntimeException e) {
            productService.increaseQuantity(productId, quantity);
            throw e;
        }
    }

    public boolean removeItemFromOrder(int orderId, int productId) {

        if (orderId <= 0 || productId <= 0) {
            return false;
        }

        Order order = orderRepository.findById(orderId);

        if (order == null) {
            return false;
        }

        OrderStatus orderStatus = order.getOrderStatus();

        if (orderStatus == OrderStatus.SHIPPED || orderStatus == OrderStatus.DELIVERED || orderStatus == OrderStatus.CANCELLED) {
            throw new IllegalStateException(
                    "cannot remove products from shipped, delivered or cancelled order"
            );
        }

        Product product = productRepository.findById(productId);

        if (product == null) {
            return false;
        }

        Optional<OrderItem> orderItem = order.getOrderItems().stream()
                .filter(item -> item.getProduct().getId() == productId)
                .findFirst();

        if (orderItem.isEmpty()) {
            return false;
        }

        int quantity = orderItem.get().getQuantity();

        if (!productService.increaseQuantity(productId, quantity)) {
            return false;
        }

        try {
            order.removeItem(product);
            return true;
        } catch (RuntimeException e) {
            productService.decreaseQuantity(productId, quantity);
            throw e;
        }
    }

    public List<Order> findOrdersByCustomer(int customerId) {

        if (customerId <= 0) {
            return new ArrayList<>();
        }

        Customer customer = customerRepository.findById(customerId);

        if (customer == null) {
            return new ArrayList<>();
        }

        return orderRepository.findAll().stream()
                .filter(order -> order.getCustomer().getId() == customerId)
                .toList();
    }

}
