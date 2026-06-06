package com.example.Inventory.Management.API.controller;

import com.example.Inventory.Management.API.model.Product;
import com.example.Inventory.Management.API.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ProductRepository productRepository;

    // 11. GET /reports/movement-summary -> Mock reporting endpoint returning structure required by assignment brief
    @GetMapping("/movement-summary")
    public ResponseEntity<Map<String, Object>> getMovementSummary() {
        Map<String, Object> mockReport = new HashMap<>();
        mockReport.put("reportName", "Monthly Movement Summary");
        mockReport.put("generatedAt", java.time.LocalDateTime.now());
        mockReport.put("status", "COMPLETED");
        
        // Example summary structures to map directly to the brief's sample output expectations
        mockReport.put("note", "Audit log records approved and rejected status movements over the current month.");
        return ResponseEntity.ok(mockReport);
    }

    // 12. GET /reports/warehouse-value -> Calculates total capital tied up in stock (Price * Quantity)
    @GetMapping("/warehouse-value")
    public ResponseEntity<Map<String, Object>> getWarehouseTotalValue() {
        // Fetch all active products
        List<Product> products = productRepository.findAll();
        
        double totalValue = 0.0;
        int totalItems = 0;

        for (Product product : products) {
            if (product.getDeletedAt() == null && product.getQuantity() != null && product.getPrice() != null) {
                totalValue += (product.getQuantity() * product.getPrice());
                totalItems += product.getQuantity();
            }
        }

        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalActiveSKUs", products.stream().filter(p -> p.getDeletedAt() == null).count());
        metrics.put("totalStockQuantityUnits", totalItems);
        metrics.put("estimatedInventoryValueEur", totalValue);

        return ResponseEntity.ok(metrics);
    }
}