package com.example.erp.repository;

import com.example.erp.entity.ApRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;

public interface ApRecordRepository extends JpaRepository<ApRecord, Long>, JpaSpecificationExecutor<ApRecord> {
	java.util.Optional<ApRecord> findFirstByPurchaseOrderCodeOrderByIdDesc(String purchaseOrderCode);
	void deleteByPurchaseOrderCode(String purchaseOrderCode);

    @Query("SELECT SUM(a.amount) FROM ApRecord a WHERE a.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") String status);
}
