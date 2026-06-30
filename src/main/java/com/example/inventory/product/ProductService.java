package com.example.inventory.product;

import com.example.inventory.stock.StockMovement;
import com.example.inventory.stock.StockMovementRepository;
import com.example.inventory.stock.StockMovementResponse;
import jakarta.transaction.Transactional;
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
    public ProductResponse createProduct(CreateProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateSkuException(sku);
        }

        Product product = new Product(sku, request.name().trim(), cleanDescription(request.description()));
        return ProductResponse.from(productRepository.save(product));
    }

    public List<ProductResponse> getProducts() {
        return productRepository.findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse getProduct(Long id) {
        return ProductResponse.from(findProduct(id));
    }

    public StockResponse getStock(Long id) {
        return StockResponse.from(findProduct(id));
    }

    @Transactional
    public ProductResponse stockIn(Long id, int quantity, String remarks) {
        Product product = findProductForUpdate(id);
        product.addStock(quantity);
        stockMovementRepository.save(StockMovement.stockIn(product, quantity, product.getCurrentStock(), remarks));
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse stockOut(Long id, int quantity, String remarks) {
        Product product = findProductForUpdate(id);
        product.removeStock(quantity);
        stockMovementRepository.save(StockMovement.stockOut(product, quantity, product.getCurrentStock(), remarks));
        return ProductResponse.from(product);
    }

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
