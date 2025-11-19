package com.example.erp.repository;

import com.example.erp.entity.ArRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface ArRecordRepository extends JpaRepository<ArRecord, Long>, JpaSpecificationExecutor<ArRecord> {
    List<ArRecord> findBySalesOrderCodeOrderByIdAsc(String salesOrderCode);

    @Query("SELECT SUM(a.amount) FROM ArRecord a WHERE a.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") String status);
}
