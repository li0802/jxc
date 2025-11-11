package com.example.bookshop.repository;

import com.example.bookshop.entity.GrnReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrnReceiptRepository extends JpaRepository<GrnReceipt, Long> {
}

