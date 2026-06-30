package com.example.inventory.stock;

import java.time.OffsetDateTime;

public record StockMovementResponse(
        Long id,
        Long productId,
        StockMovementType type,
        Integer quantity,
        Integer stockAfter,
        String remarks,
        OffsetDateTime createdAt
) {
    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getType(),
                movement.getQuantity(),
                movement.getStockAfter(),
                movement.getRemarks(),
                movement.getCreatedAt()
        );
    }
}
