package com.example.erp.repository;

import com.example.erp.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, String>, JpaSpecificationExecutor<PurchaseOrder> {
	PurchaseOrder findTopByCodeStartingWithOrderByCodeDesc(String prefix);

	@Query("SELECT SUM(p.totalAmount) FROM PurchaseOrder p WHERE p.receiveDate BETWEEN :startDate AND :endDate")
	BigDecimal sumTotalAmountByReceiveDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

	List<PurchaseOrder> findByReceiveDateBetween(LocalDate startDate, LocalDate endDate);
}
