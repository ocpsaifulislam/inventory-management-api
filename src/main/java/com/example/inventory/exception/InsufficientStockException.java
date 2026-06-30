package com.example.inventory.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(Long productId, int availableStock, int requestedQuantity) {
        super("Product " + productId + " has only " + availableStock
                + " items available, but " + requestedQuantity + " were requested");
    }
}
