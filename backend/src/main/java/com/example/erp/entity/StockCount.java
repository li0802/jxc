package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "stock_counts")
public class StockCount {

    @Id
    @Column(length = 50)
    private String code;

    @Column(name = "created_by", length = 64)
    private String createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(length = 20)
    private String status; // DRAFT / COUNTING / PENDING_CONFIRM / FINISHED

    @Column(length = 255)
    private String note;

    @Column(name = "total_items")
    private Integer totalItems;

    @Column(name = "total_diff_qty")
    private Integer totalDiffQty;

    @Column(name = "total_diff_amount", precision = 12, scale = 2)
    private BigDecimal totalDiffAmount;

    @OneToMany(mappedBy = "stockCount", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockCountItem> items;
}

