package com.example.erp.repository;

import com.example.erp.entity.ArRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ArRecordRepository extends JpaRepository<ArRecord, Long>, JpaSpecificationExecutor<ArRecord> {
    List<ArRecord> findBySalesOrderCodeOrderByIdAsc(String salesOrderCode);
}
