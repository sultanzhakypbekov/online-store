package com.sultanzhakypbekov.onlinestore.model;

import com.sultanzhakypbekov.onlinestore.repository.Identifiable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order implements Identifiable {
    private final int id;
    private final Customer customer;
    private final List<OrderItem> orderItems;
    private final LocalDateTime date;
    private OrderStatus orderStatus;

    public Order(int id, Customer customer, List<OrderItem> orderItems, LocalDateTime date, OrderStatus orderStatus) {

        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }

        if (customer == null) {
            throw new IllegalArgumentException("customer cannot be null");
        }

        if (orderItems == null || orderItems.isEmpty()) {
            throw new IllegalArgumentException("orderItems cannot be null or empty");
        }

        for (OrderItem item : orderItems) {
            if (item == null) {
                throw new IllegalArgumentException("orderItems cannot contain null elements");
            }
        }

        for (int i = 0; i < orderItems.size(); i++) {
            for (int j = i + 1; j < orderItems.size(); j++) {
                if (orderItems.get(i).getProduct()
                        .equals(orderItems.get(j).getProduct())) {
                    throw new IllegalArgumentException("duplicate products are not allowed");
                }
            }
        }

        if (date == null) {
            throw new IllegalArgumentException("date cannot be null");
        }

        if (orderStatus == null) {
            throw new IllegalArgumentException("orderStatus cannot be null");
        }

        this.id = id;
        this.customer = customer;
        this.orderItems = new ArrayList<>(orderItems.stream()
                .map(item -> new OrderItem(item.getProduct(), item.getQuantity()))
                .toList());
        this.date = date;
        this.orderStatus = orderStatus;
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getOrderItems() {
        return orderItems.stream()
                .map(item -> new OrderItem(item.getProduct(), item.getQuantity()))
                .toList();
    }

    public LocalDateTime getDate() {
        return date;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", customer=" + customer +
                ", orderItems=" + orderItems +
                ", date=" + date +
                ", orderStatus=" + orderStatus +
                '}';
    }

    public void updateStatus(OrderStatus newStatus) {

        if (newStatus == null){
            throw new IllegalArgumentException("status cannot be null");
        }

        if (newStatus == OrderStatus.CANCELLED &&
                (orderStatus == OrderStatus.NEW ||
                 orderStatus == OrderStatus.PROCESSING)){
            orderStatus = OrderStatus.CANCELLED;
        }

        else if (newStatus == OrderStatus.PROCESSING &&
                (orderStatus == OrderStatus.NEW)){
            orderStatus = OrderStatus.PROCESSING;
        }

        else if (newStatus == OrderStatus.SHIPPED &&
                (orderStatus == OrderStatus.PROCESSING)){
            orderStatus = OrderStatus.SHIPPED;
        }

        else if (newStatus == OrderStatus.DELIVERED &&
                (orderStatus == OrderStatus.SHIPPED)){
            orderStatus = OrderStatus.DELIVERED;
        }

        else {
            throw new IllegalStateException("cannot update status");
        }
    }

    public void addItem(Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException("product cannot be null");
        }

        if (quantity <= 0){
            throw new IllegalArgumentException("quantity must be positive");
        }

        if (orderStatus == OrderStatus.SHIPPED || orderStatus == OrderStatus.DELIVERED || orderStatus == OrderStatus.CANCELLED ){
            throw new IllegalStateException("cannot add products in shipped, delivered or cancelled order");
        }

        boolean productFound = false;

        for (OrderItem item : orderItems){
            Product existingProduct = item.getProduct();

            if (product.equals(existingProduct)){
                productFound = true;
                item.increaseQuantity(quantity);
                break;
            }
        }

        if (!productFound){
            orderItems.add(new OrderItem(product, quantity));
        }
    }

    public void removeItem(Product product) {

        if (product == null) {
            throw new IllegalArgumentException("product cannot be null");
        }

        if (orderStatus == OrderStatus.SHIPPED || orderStatus == OrderStatus.DELIVERED || orderStatus == OrderStatus.CANCELLED ){
            throw new IllegalStateException("cannot remove products in shipped, delivered or cancelled order");
        }

        boolean productExists = orderItems.stream()
                .anyMatch(item -> product.equals(item.getProduct()));

        if (!productExists){
            throw new IllegalArgumentException("product not found");
        }

        if (orderItems.size() == 1) {
            throw new IllegalStateException("cannot remove the last item from order");
        }

        orderItems.removeIf(item -> product.equals(item.getProduct()));

    }

    public BigDecimal getTotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (OrderItem item : orderItems) {
            BigDecimal subtotal = item.getSubtotal();
            sum = sum.add(subtotal);
        }
        return sum;
    }

}
