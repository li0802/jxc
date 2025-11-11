package com.example.bookshop.repository;

import com.example.bookshop.entity.GrnItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GrnItemRepository extends JpaRepository<GrnItem, Long> {
    List<GrnItem> findByGrnId(Long grnId);
}

