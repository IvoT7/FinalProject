package com.example.Inventory.Management.API.controller;

import com.example.Inventory.Management.API.model.Product;
import com.example.Inventory.Management.API.model.StockMovement;
import com.example.Inventory.Management.API.repository.ProductRepository;
import com.example.Inventory.Management.API.repository.StockMovementRepository;
import com.example.Inventory.Management.API.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;
    private final InventoryService inventoryService;

    // 1. POST /products -> Register a brand new product
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody Product product) {
        if (product.getQuantity() == null) {
            product.setQuantity(0);
        }
        Product savedProduct = productRepository.save(product);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    // 2. GET /products -> List active products, filter by low-stock and supplier
    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Boolean lowStock,
            @RequestParam(required = false) Long supplierId) {
        
        Pageable pageable = PageRequest.of(page, size);
        
        if (Boolean.TRUE.equals(lowStock)) {
            return ResponseEntity.ok(productRepository.findByQuantityLessThanAndDeletedAtIsNull(5, pageable));
        }
        
        if (supplierId != null) {
            return ResponseEntity.ok(productRepository.findBySupplierIdAndDeletedAtIsNull(supplierId, pageable));
        }
        
        return ResponseEntity.ok(productRepository.findAllByDeletedAtIsNull(pageable));
    }

    // 3. GET /products/{id} -> Retrieve one single active product
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Product not found or soft-deleted with ID: " + id));
        return ResponseEntity.ok(product);
    }

    // 3.5 GET /products/{id}/stock -> Current stock level
    @GetMapping("/{id}/stock")
    public ResponseEntity<Map<String, Integer>> getProductStock(@PathVariable Long id) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Product not found or soft-deleted with ID: " + id));
        
        Map<String, Integer> response = new HashMap<>();
        response.put("currentStock", product.getQuantity());
        return ResponseEntity.ok(response);
    }

    // 4. POST /products/{id}/movements -> Record a stock movement
    @PostMapping("/{id}/movements")
    public ResponseEntity<StockMovement> recordMovement(
            @PathVariable Long id,
            @RequestBody StockMovement movementRequest) {
        
        StockMovement movement = inventoryService.recordMovement(
                id,
                movementRequest.getQuantity(),
                movementRequest.getType(),
                movementRequest.getReason()
        );
        
        return new ResponseEntity<>(movement, HttpStatus.CREATED);
    }

    // 5. GET /products/{id}/movements -> Transaction history
    @GetMapping("/{id}/movements")
    public ResponseEntity<Page<StockMovement>> getProductMovements(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(stockMovementRepository.findByProductId(id, pageable));
    }

    // 6. POST /products/{id}/restock-alert -> Update threshold
    @PostMapping("/{id}/restock-alert")
    public ResponseEntity<Product> setRestockThreshold(
            @PathVariable Long id,
            @RequestParam Integer threshold) {
        
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
        
        product.setLowStockThreshold(threshold);
        return ResponseEntity.ok(productRepository.save(product));
    }

    // 7. DELETE /products/{id} -> Soft delete
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> softDeleteProduct(@PathVariable Long id) {
        Product product = productRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Product not found or already deleted with ID: " + id));
        
        product.setDeletedAt(LocalDateTime.now());
        productRepository.save(product);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Product soft-deleted successfully.");
        response.put("productId", id);
        response.put("deletedAt", product.getDeletedAt());
        
        return ResponseEntity.ok(response);
    }

    // 8. GET /reports/movement-summary -> Actual Database Query
    @GetMapping("/reports/movement-summary")
    public ResponseEntity<List<Map<String, Object>>> getMovementSummary() {
        return ResponseEntity.ok(stockMovementRepository.getMovementSummaryReport());
    }
}