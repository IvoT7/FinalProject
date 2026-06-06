package com.example.Inventory.Management.API.repository;

import com.example.Inventory.Management.API.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    Page<Product> findAllByDeletedAtIsNull(Pageable pageable);
    
    Optional<Product> findByIdAndDeletedAtIsNull(Long id);
    
    Optional<Product> findBySkuAndDeletedAtIsNull(String sku);
    
    Page<Product> findByNameContainingIgnoreCaseAndDeletedAtIsNull(String name, Pageable pageable);
    
    Page<Product> findByQuantityLessThanAndDeletedAtIsNull(Integer threshold, Pageable pageable);

    // ADD THIS TO ProductRepository.java
    @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id AND p.deletedAt IS NULL")
    Optional<Product> findByIdWithLock(@org.springframework.data.repository.query.Param("id") Long id);
}