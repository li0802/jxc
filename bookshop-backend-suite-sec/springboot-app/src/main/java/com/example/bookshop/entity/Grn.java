package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "grn")
public class Grn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "grn_no")
    private String grnNo;

    @Column(name = "po_id")
    private Long poId;

    @Column(name = "location_id")
    private Long locationId;

    @Column(name = "received_at")
    private Instant receivedAt;
}
