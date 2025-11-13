package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ap_records")
public class ApRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32, nullable = false)
    private String purchaseOrderCode;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(length = 16, nullable = false)
    private String status; // 未付款 / 已付款

    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
