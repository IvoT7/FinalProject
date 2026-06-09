package com.example.Inventory.Management.API.controller;

import com.example.Inventory.Management.API.model.Supplier;
import com.example.Inventory.Management.API.repository.SupplierRepository;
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
import java.util.Map;

@RestController
@RequestMapping("/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierRepository supplierRepository;

    // 8. POST /suppliers -> Register a brand new supplier (With Validation!)
    @PostMapping
    public ResponseEntity<Supplier> createSupplier(@Valid @RequestBody Supplier supplier) {
        Supplier savedSupplier = supplierRepository.save(supplier);
        return new ResponseEntity<>(savedSupplier, HttpStatus.CREATED);
    }

    // 9. GET /suppliers -> Paginated lookup of non-deleted suppliers
    @GetMapping
    public ResponseEntity<Page<Supplier>> getAllSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(supplierRepository.findAllByDeletedAtIsNull(pageable));
    }

    // 10. GET /suppliers/{id} -> Retrieve one single supplier
    @GetMapping("/{id}")
    public ResponseEntity<Supplier> getSupplierById(@PathVariable Long id) {
        Supplier supplier = supplierRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found or soft-deleted with ID: " + id));
        return ResponseEntity.ok(supplier);
    }

    // 11. DELETE /suppliers/{id} -> Soft delete a supplier 
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> softDeleteSupplier(@PathVariable Long id) {
        Supplier supplier = supplierRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found or already deleted with ID: " + id));

        supplier.setDeletedAt(LocalDateTime.now());
        supplierRepository.save(supplier);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Supplier soft-deleted successfully.");
        response.put("supplierId", id);
        response.put("deletedAt", supplier.getDeletedAt());

        return ResponseEntity.ok(response);
    }
}