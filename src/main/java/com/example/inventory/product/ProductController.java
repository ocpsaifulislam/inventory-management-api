package com.example.inventory.product;

import com.example.inventory.stock.StockMovementRequest;
import com.example.inventory.stock.StockMovementResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
        return productService.createProduct(request);
    }

    @GetMapping
    public List<ProductResponse> getProducts() {
        return productService.getProducts();
    }

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable @Positive Long id) {
        return productService.getProduct(id);
    }

    @GetMapping("/{id}/stock")
    public StockResponse getStock(@PathVariable @Positive Long id) {
        return productService.getStock(id);
    }

    @PostMapping("/{id}/stock-in")
    public ProductResponse stockIn(
            @PathVariable @Positive Long id,
            @Valid @RequestBody StockMovementRequest request
    ) {
        return productService.stockIn(id, request.quantity(), request.remarks());
    }

    @PostMapping("/{id}/stock-out")
    public ProductResponse stockOut(
            @PathVariable @Positive Long id,
            @Valid @RequestBody StockMovementRequest request
    ) {
        return productService.stockOut(id, request.quantity(), request.remarks());
    }

    @GetMapping("/{id}/stock-movements")
    public List<StockMovementResponse> getStockMovements(@PathVariable @Positive Long id) {
        return productService.getStockMovements(id);
    }
}
