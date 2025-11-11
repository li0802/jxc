package com.example.bookshop.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "grn")
public class Grn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 注意：不同数据库中供应商可能不在 grn 表内，此处不映射 supplierId，避免查询列不存在
}
