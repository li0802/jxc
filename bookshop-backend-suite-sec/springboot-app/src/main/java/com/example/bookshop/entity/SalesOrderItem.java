package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "sales_order_items")
public class SalesOrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "so_id")
    private Long soId;

    @Column(name = "book_id")
    private Long bookId;

    private Double qty;

    @Column(name = "unit_price")
    private Double unitPrice;

    private Double discount;

    @Column(name = "tax_rate")
    private Double taxRate;
}
