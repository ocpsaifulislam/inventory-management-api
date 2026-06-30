package com.example.inventory.controller;

import com.example.inventory.dto.CreateProductRequest;
import com.example.inventory.dto.ProductResponse;
import com.example.inventory.dto.StockMovementRequest;
import com.example.inventory.dto.StockMovementResponse;
import com.example.inventory.dto.StockResponse;
import com.example.inventory.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Products", description = "Product and inventory stock management APIs")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a product", description = "Creates a new product with zero starting stock.")
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
        return productService.createProduct(request);
    }

    @GetMapping
    @Operation(summary = "Get all products", description = "Returns all products with their current stock.")
    public List<ProductResponse> getProducts() {
        return productService.getProducts();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one product", description = "Returns a single product by id.")
    public ProductResponse getProduct(@PathVariable @Positive Long id) {
        return productService.getProduct(id);
    }

    @GetMapping("/{id}/stock")
    @Operation(summary = "Get current stock", description = "Returns only the current stock information for a product.")
    public StockResponse getStock(@PathVariable @Positive Long id) {
        return productService.getStock(id);
    }

    @PostMapping("/{id}/stock-in")
    @Operation(summary = "Stock in", description = "Adds quantity to a product and records the stock movement history.")
    public ProductResponse stockIn(
            @PathVariable @Positive Long id,
            @Valid @RequestBody StockMovementRequest request
    ) {
        return productService.stockIn(id, request.quantity(), request.remarks());
    }

    @PostMapping("/{id}/stock-out")
    @Operation(summary = "Stock out", description = "Removes quantity from a product and records the stock movement history.")
    public ProductResponse stockOut(
            @PathVariable @Positive Long id,
            @Valid @RequestBody StockMovementRequest request
    ) {
        return productService.stockOut(id, request.quantity(), request.remarks());
    }

    @GetMapping("/{id}/stock-movements")
    @Operation(summary = "Get stock movement history", description = "Returns stock-in and stock-out history for a product.")
    public List<StockMovementResponse> getStockMovements(@PathVariable @Positive Long id) {
        return productService.getStockMovements(id);
    }
}
