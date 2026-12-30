package com.sultanzhakypbekov.onlinestore.model;

import com.sultanzhakypbekov.onlinestore.repository.Identifiable;

import java.math.BigDecimal;
import java.util.Objects;

public class Product implements Identifiable {
    private final int id;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private int quantity;

    public Product(int id, String name, String category, BigDecimal price, int quantity) {

        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name cannot be empty");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("category cannot be empty");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("price cannot be null or negative");
        }

        if (quantity < 0) {
            throw new IllegalArgumentException("quantity cannot be negative");
        }

        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public boolean decreaseQuantity(int amount) {

        if (amount <= 0){
            return false;
        }

        if (quantity < amount) {
            return false;
        }

        quantity = quantity - amount;
        return true;
    }

    public boolean increaseQuantity(int amount) {

        if (amount <= 0){
            return false;
        }

        quantity = Math.addExact(quantity, amount);
        return true;
    }

}

