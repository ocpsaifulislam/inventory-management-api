package com.example.inventory.service;

import com.example.inventory.dto.CreateProductRequest;
import com.example.inventory.dto.ProductResponse;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.dto.StockResponse;
import com.example.inventory.entity.Product;
import com.example.inventory.entity.StockMovement;
import com.example.inventory.exception.DuplicateSkuException;
import com.example.inventory.exception.ProductNotFoundException;
import com.example.inventory.repository.ProductRepository;
import com.example.inventory.repository.StockMovementRepository;
import jakarta.transaction.Transactional;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public ProductService(ProductRepository productRepository, StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Transactional
    @CacheEvict(cacheNames = {"products", "productList", "productStock", "stockMovements"}, allEntries = true)
    public ProductResponse createProduct(CreateProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateSkuException(sku);
        }

        Product product = new Product(sku, request.name().trim(), cleanDescription(request.description()));
        return ProductResponse.from(productRepository.save(product));
    }

    @Cacheable(cacheNames = "productList")
    public List<ProductResponse> getProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Cacheable(cacheNames = "products", key = "#id")
    public ProductResponse getProduct(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    @Cacheable(cacheNames = "productStock", key = "#id")
    public StockResponse getStock(Long id) {
        return StockResponse.from(findProduct(id));
    }

    @Transactional
    @CacheEvict(cacheNames = {"products", "productList", "productStock", "stockMovements"}, allEntries = true)
    public ProductResponse stockIn(Long id, int quantity, String remarks) {
        Product product = findProductForUpdate(id);
        product.addStock(quantity);
        stockMovementRepository.save(StockMovement.stockIn(product, quantity, product.getCurrentStock(), remarks));
        return ProductResponse.from(product);
    }

    @Transactional
    @CacheEvict(cacheNames = {"products", "productList", "productStock", "stockMovements"}, allEntries = true)
    public ProductResponse stockOut(Long id, int quantity, String remarks) {
        Product product = findProductForUpdate(id);
        product.removeStock(quantity);
        stockMovementRepository.save(StockMovement.stockOut(product, quantity, product.getCurrentStock(), remarks));
        return ProductResponse.from(product);
    }

    @Cacheable(cacheNames = "stockMovements", key = "#id")
    public List<StockMovementResponse> getStockMovements(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }

        return stockMovementRepository.findByProductIdOrderByCreatedAtDesc(id)
                .stream()
                .map(StockMovementResponse::from)
                .toList();
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Product findProductForUpdate(Long id) {
        return productRepository.findByIdForUpdate(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private String cleanDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        return description.trim();
    }
}
