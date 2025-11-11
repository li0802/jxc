package com.example.bookshop.repository;

import com.example.bookshop.entity.ApPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApPaymentRepository extends JpaRepository<ApPayment, Long> {
    List<ApPayment> findByGrnId(Long grnId);
}

