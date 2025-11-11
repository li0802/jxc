package com.example.bookshop.repository;

import com.example.bookshop.entity.Grn;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrnRepository extends JpaRepository<Grn, Long> {
    Page<Grn> findAll(Pageable pageable);
}

