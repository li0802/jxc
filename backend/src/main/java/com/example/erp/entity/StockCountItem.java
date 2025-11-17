package com.example.erp.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
@Table(name = "stock_count_items")
public class StockCountItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "count_code", referencedColumnName = "code")
    @JsonBackReference
    private StockCount stockCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @Column(name = "snapshot_qty")
    private int snapshotQty;

    @Column(name = "counted_qty")
    private int countedQty;

    @Column(name = "diff_qty")
    private int diffQty;

    @Column(name = "snapshot_price", precision = 10, scale = 2)
    private BigDecimal snapshotPrice;

    @Column(name = "diff_amount", precision = 12, scale = 2)
    private BigDecimal diffAmount;

    @Column(length = 255)
    private String note;
}

