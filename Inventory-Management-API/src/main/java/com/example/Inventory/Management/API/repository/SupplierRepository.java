package com.example.Inventory.Management.API.repository;

import com.example.Inventory.Management.API.model.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Page<Supplier> findAllByDeletedAtIsNull(Pageable pageable);
    Optional<Supplier> findByIdAndDeletedAtIsNull(Long id);
}