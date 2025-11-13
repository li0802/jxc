package com.example.erp.repository;

import com.example.erp.entity.SupplierBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierBookRepository extends JpaRepository<SupplierBook, Long> {
    List<SupplierBook> findBySupplier_Id(Long supplierId);
    Optional<SupplierBook> findBySupplier_IdAndBook_Id(Long supplierId, Long bookId);
}
