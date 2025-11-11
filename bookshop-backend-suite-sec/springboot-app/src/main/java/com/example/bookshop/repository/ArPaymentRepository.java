package com.example.bookshop.repository;

import com.example.bookshop.entity.ArPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArPaymentRepository extends JpaRepository<ArPayment, Long> {
    List<ArPayment> findBySoId(Long soId);
}

