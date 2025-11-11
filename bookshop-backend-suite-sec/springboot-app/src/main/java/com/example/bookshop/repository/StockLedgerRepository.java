package com.example.bookshop.repository;

import com.example.bookshop.entity.StockLedger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StockLedgerRepository extends JpaRepository<StockLedger, Long>, JpaSpecificationExecutor<StockLedger> {
    Page<StockLedger> findAll(Pageable pageable);
    java.util.List<com.example.bookshop.entity.StockLedger> findByReasonAndRefId(String reason, Long refId);
}
