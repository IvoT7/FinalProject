package com.example.Inventory.Management.API.repository;

import com.example.Inventory.Management.API.model.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    
    Page<StockMovement> findByProductId(Long productId, Pageable pageable);

    // This native SQL query fulfills the Report requirement!
    @Query(value = "SELECT p.sku as sku, MONTH(sm.occurred_at) as month, " +
                   "SUM(CASE WHEN sm.quantity > 0 THEN sm.quantity ELSE 0 END) as totalIn, " +
                   "SUM(CASE WHEN sm.quantity < 0 THEN sm.quantity ELSE 0 END) as totalOut " +
                   "FROM stock_movement sm JOIN product p ON sm.product_id = p.id " +
                   "WHERE sm.status = 'APPROVED' " +
                   "GROUP BY p.sku, MONTH(sm.occurred_at)", nativeQuery = true)
    List<Map<String, Object>> getMovementSummaryReport();
}