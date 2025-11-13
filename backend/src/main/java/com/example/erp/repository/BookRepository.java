package com.example.erp.repository;

import com.example.erp.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);
    boolean existsBySku(String sku);
    Optional<Book> findBySku(String sku);

    Page<Book> findByTitleContainingIgnoreCaseOrIsbnContainingOrSkuContaining(
            String title, String isbn, String sku, Pageable pageable
    );
}
