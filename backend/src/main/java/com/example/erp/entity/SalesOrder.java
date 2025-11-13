package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "sales_orders")
public class SalesOrder {

    @Id
    @Column(length = 32)
    private String code; // SO0001

    @Column(length = 16)
    private String status; // 草稿 / 完成

    private LocalDateTime createdAt;

    @Column(precision = 12, scale = 2)
    private BigDecimal amount;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SalesOrderItem> items;
}
