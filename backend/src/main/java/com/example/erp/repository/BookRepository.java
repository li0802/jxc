package com.example.erp.repository;

import com.example.erp.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);
    boolean existsBySku(String sku);
    Optional<Book> findBySku(String sku);

    Page<Book> findByTitleContainingIgnoreCaseOrIsbnContainingOrSkuContaining(
            String title, String isbn, String sku, Pageable pageable
    );

    @Query("SELECT SUM(b.price * b.stock) FROM Book b WHERE b.enabled = true")
    BigDecimal sumInventoryValue();
}
