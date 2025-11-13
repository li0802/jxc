package com.example.erp.repository;

import com.example.erp.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, String>, JpaSpecificationExecutor<PurchaseOrder> {
	PurchaseOrder findTopByCodeStartingWithOrderByCodeDesc(String prefix);
}
