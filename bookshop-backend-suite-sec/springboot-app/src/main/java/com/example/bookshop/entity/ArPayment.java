package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "ar_payments")
public class ArPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 对应 SO 的 refId，沿用当前账单分组口径
    private Long soId;
    private Double amount;
    private String method;
    private Instant createdTime;
}

