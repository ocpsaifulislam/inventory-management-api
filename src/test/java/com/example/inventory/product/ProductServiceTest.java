package com.example.inventory.product;

import com.example.inventory.stock.StockMovement;
import com.example.inventory.stock.StockMovementRepository;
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
