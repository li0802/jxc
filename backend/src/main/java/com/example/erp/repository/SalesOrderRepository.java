package com.example.erp.repository;

import com.example.erp.entity.SalesOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, String>, JpaSpecificationExecutor<SalesOrder> {

    @Query("SELECT SUM(s.amount) FROM SalesOrder s WHERE s.status = :status AND s.createdAt BETWEEN :startDate AND :endDate")
    BigDecimal sumAmountByStatusAndCreatedAtBetween(@Param("status") String status, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    List<SalesOrder> findByStatusAndCreatedAtBetween(String status, LocalDateTime startDate, LocalDateTime endDate);
}
