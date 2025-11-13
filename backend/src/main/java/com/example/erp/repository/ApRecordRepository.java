package com.example.erp.repository;

import com.example.erp.entity.ApRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ApRecordRepository extends JpaRepository<ApRecord, Long>, JpaSpecificationExecutor<ApRecord> {
	java.util.Optional<ApRecord> findFirstByPurchaseOrderCodeOrderByIdDesc(String purchaseOrderCode);
	void deleteByPurchaseOrderCode(String purchaseOrderCode);
}
