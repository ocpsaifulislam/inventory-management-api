package com.example.inventory.product;

public record StockResponse(
        Long productId,
        String sku,
        String name,
        Integer currentStock
) {
    public static StockResponse from(Product product) {
        return new StockResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCurrentStock()
        );
    }
}
