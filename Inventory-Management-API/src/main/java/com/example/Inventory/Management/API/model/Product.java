package com.example.Inventory.Management.API.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name cannot be blank")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "SKU cannot be blank")
    @Column(unique = true, nullable = false)
    private String sku;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price cannot be negative")
    private Double price;

    // Added to satisfy the "filter by supplier" requirement
    @NotNull(message = "Supplier ID is required")
    private Long supplierId;

    private Integer quantity = 0; 
    
    private Integer lowStockThreshold = 5; 

    private LocalDateTime deletedAt; 
}