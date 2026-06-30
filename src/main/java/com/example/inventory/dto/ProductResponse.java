package com.example.inventory.dto;

import com.example.inventory.entity.Product;

import java.time.OffsetDateTime;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        Integer currentStock,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getCurrentStock(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
