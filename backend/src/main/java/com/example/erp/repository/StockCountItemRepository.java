package com.example.erp.repository;

import com.example.erp.entity.StockCountItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockCountItemRepository extends JpaRepository<StockCountItem, Long> {

    List<StockCountItem> findByStockCount_Code(String code);
}

