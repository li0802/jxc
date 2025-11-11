package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "grn_items")
public class GrnItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grn_id")
    private Long grnId;

    @Column(name = "book_id")
    private Long bookId;

    private Double qty;

    @Column(name = "unit_cost")
    private Double unitCost;
}

