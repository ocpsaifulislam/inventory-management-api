package com.example.inventory.service;

import com.example.inventory.dto.ProductResponse;
import com.example.inventory.entity.Product;
import com.example.inventory.entity.StockMovement;
import com.example.inventory.exception.InsufficientStockException;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.StockMovementRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductServiceTest {

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final StockMovementRepository stockMovementRepository = mock(StockMovementRepository.class);
    private final ProductService productService = new ProductService(productRepository, stockMovementRepository);

    @Test
    void stockInAddsQuantityAndRecordsHistory() {
        Product product = new Product("PEN-001", "Ball Pen", null);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.stockIn(1L, 10, "Purchase");

        assertThat(response.currentStock()).isEqualTo(10);
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void stockOutRejectsMoreThanAvailableStock() {
        Product product = new Product("PEN-001", "Ball Pen", null);
        product.addStock(3);
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.stockOut(1L, 5, "Sale"))
                .isInstanceOf(InsufficientStockException.class);
    }
}
