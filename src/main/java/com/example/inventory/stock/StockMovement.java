package com.example.inventory.stock;

import com.example.inventory.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "stock_movement_seq")
    @SequenceGenerator(name = "stock_movement_seq", sequenceName = "stock_movement_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StockMovementType type;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer stockAfter;

    @Column(length = 500)
    private String remarks;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected StockMovement() {
    }

    private StockMovement(Product product, StockMovementType type, int quantity, int stockAfter, String remarks) {
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.stockAfter = stockAfter;
        this.remarks = cleanRemarks(remarks);
    }

    public static StockMovement stockIn(Product product, int quantity, int stockAfter, String remarks) {
        return new StockMovement(product, StockMovementType.STOCK_IN, quantity, stockAfter, remarks);
    }

    public static StockMovement stockOut(Product product, int quantity, int stockAfter, String remarks) {
        return new StockMovement(product, StockMovementType.STOCK_OUT, quantity, stockAfter, remarks);
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public StockMovementType getType() {
        return type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public Integer getStockAfter() {
        return stockAfter;
    }

    public String getRemarks() {
        return remarks;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    private String cleanRemarks(String remarks) {
        if (remarks == null || remarks.isBlank()) {
            return null;
        }
        return remarks.trim();
    }
}
