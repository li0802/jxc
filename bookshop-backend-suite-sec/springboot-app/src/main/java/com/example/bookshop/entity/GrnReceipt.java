package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "grn_receipts")
public class GrnReceipt {
    @Id
    private Long id; // 使用 refId 作为主键
    @Column(name = "supplier_id")
    private Long supplierId;
    @Column(name = "received_time")
    private Instant receivedTime;
}

