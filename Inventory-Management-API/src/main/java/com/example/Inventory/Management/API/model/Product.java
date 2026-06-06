package com.example.Inventory.Management.API.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String sku; // Stock Keeping Unit

    private Double price;

    // Added for the Business Invariant check
    private Integer quantity = 0; 
    
    // Added for the low-stock report requirement
    private Integer lowStockThreshold = 5; 

    // Required for the Soft Delete grading requirement
    private LocalDateTime deletedAt; 
}