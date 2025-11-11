package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "ap_payments")
public class ApPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 对应 GRN 的 refId
    private Long grnId;
    private Double amount;
    private String method;
    private Instant createdTime;
}

