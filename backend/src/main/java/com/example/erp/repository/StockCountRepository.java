package com.example.erp.repository;

import com.example.erp.entity.StockCount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockCountRepository extends JpaRepository<StockCount, String> {

    List<StockCount> findAllByOrderByCreatedAtDesc();

    List<StockCount> findByStatusOrderByCreatedAtDesc(String status);

    StockCount findTopByCodeStartingWithOrderByCodeDesc(String prefix);
}

