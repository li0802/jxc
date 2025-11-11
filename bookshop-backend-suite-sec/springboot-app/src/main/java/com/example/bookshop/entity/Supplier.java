package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "suppliers")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String contact;
    private String phone;
    private String email;
    @Column(name = "tax_no")
    private String taxNo;
    private String address;
    @Column(name = "payment_terms")
    private String paymentTerms;
    @Column(name = "is_active")
    private Boolean active;
}
