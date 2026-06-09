package com.example.Inventory.Management.API.repository;

import com.example.Inventory.Management.API.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    Page<Product> findAllByDeletedAtIsNull(Pageable pageable);
    
    Optional<Product> findByIdAndDeletedAtIsNull(Long id);
    
    Optional<Product> findBySkuAndDeletedAtIsNull(String sku);
    
    Page<Product> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name, Pageable pageable);
    
    Page<Product> findByQuantityLessThanAndDeletedAtIsNull(Integer threshold, Pageable pageable);

    Page<Product> findBySupplierIdAndDeletedAtIsNull(Long supplierId, Pageable pageable);

    // The Pessimistic Lock for the Business Invariant
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<Product> findByIdWithLock(@Param("id") Long id);
}