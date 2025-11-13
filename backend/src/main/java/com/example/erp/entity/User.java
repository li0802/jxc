package com.example.erp.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false, length = 128)
    private String password; // 建议存BCrypt哈希

    @Column(nullable = false, length = 32)
    private String role; // admin / staff

    @Column(length = 64)
    private String name;
}
