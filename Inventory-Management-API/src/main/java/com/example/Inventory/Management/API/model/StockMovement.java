package com.example.Inventory.Management.API.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity 
@Data
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private String type; // "SUPPLY", "SALE", "WRITE_OFF"

    @Column(nullable = false)
    private Integer quantity; // Negative for sales, positive for supply

    private String reason;

    private LocalDateTime occurredAt;

    @Column(nullable = false)
    private String status; // "APPROVED" or "REJECTED" (Crucial for your audit log)
}