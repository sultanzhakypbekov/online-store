package com.sultanzhakypbekov.onlinestore.service;

import com.sultanzhakypbekov.onlinestore.model.Product;
import com.sultanzhakypbekov.onlinestore.repository.ProductRepository;

public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public boolean checkAvailability(int productId, int requestedQuantity) {
        Product product = productRepository.findById(productId);

        if (product == null || requestedQuantity <= 0) {
            return false;
        }

        return product.getQuantity() >= requestedQuantity;
    }

    public boolean decreaseQuantity(int productId, int amount) {
        Product product = productRepository.findById(productId);

        if (product == null || amount <= 0) {
            return false;
        }

        return product.decreaseQuantity(amount);
    }

    public boolean increaseQuantity(int productId, int amount) {
        Product product = productRepository.findById(productId);

        if (product == null || amount <= 0) {
            return false;
        }

        return product.increaseQuantity(amount);
    }

}