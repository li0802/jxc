package com.example.erp.repository;

import com.example.erp.entity.ArRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ArRecordRepository extends JpaRepository<ArRecord, Long>, JpaSpecificationExecutor<ArRecord> {
}
