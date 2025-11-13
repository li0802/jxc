package com.example.erp.service;

import com.example.erp.entity.*;
import com.example.erp.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class SalesOrderService {

    private final SalesOrderRepository orderRepo;
    private final BookRepository bookRepo;
    private final ArRecordRepository arRepo;

    public SalesOrderService(SalesOrderRepository orderRepo,
                             BookRepository bookRepo,
                             ArRecordRepository arRepo) {
        this.orderRepo = orderRepo;
        this.bookRepo = bookRepo;
        this.arRepo = arRepo;
    }

    public Page<SalesOrder> list(Pageable pageable){
        return orderRepo.findAll(pageable);
    }

    public SalesOrder get(String code){
        return orderRepo.findById(code).orElseThrow(() -> new EntityNotFoundException("SalesOrder not found"));
    }

    public SalesOrder createOrUpdate(SalesOrder order){
        boolean existed = orderRepo.existsById(order.getCode());
        SalesOrder before = existed ? get(order.getCode()) : null;
        String oldStatus = before == null ? "草稿" : before.getStatus();
        if(order.getCreatedAt() == null){
            order.setCreatedAt(LocalDateTime.now());
        }
        // 计算 amount
        BigDecimal total = BigDecimal.ZERO;
        if(order.getItems() != null){
            for(SalesOrderItem item : order.getItems()){
                if(item.getBook() != null && item.getBook().getSku() != null){
                    Book b = bookRepo.findBySku(item.getBook().getSku())
                            .orElseThrow(() -> new EntityNotFoundException("Book not found: " + item.getBook().getSku()));
                    item.setBook(b);
                }
                BigDecimal line = item.getPrice().multiply(BigDecimal.valueOf(item.getQty()));
                total = total.add(line);
                item.setOrder(order);
            }
        }
        order.setAmount(total);
        if(order.getStatus() == null){
            order.setStatus("草稿");
        }
        SalesOrder saved = orderRepo.save(order);

        // 草稿 -> 完成：扣减库存 & 生成 AR
        if(!"完成".equals(oldStatus) && "完成".equals(order.getStatus())){
            // 扣减库存
            if(saved.getItems() != null){
                for(SalesOrderItem item : saved.getItems()){
                    Book b = item.getBook();
                    if(b.getStock() < item.getQty()){
                        throw new IllegalArgumentException("库存不足: " + b.getTitle());
                    }
                    b.setStock(b.getStock() - item.getQty());
                    bookRepo.save(b);
                }
            }
            ArRecord ar = new ArRecord();
            ar.setSalesOrderCode(saved.getCode());
            ar.setAmount(saved.getAmount());
            ar.setStatus("未收款");
            ar.setCreatedAt(LocalDateTime.now());
            arRepo.save(ar);
        }
        return saved;
    }

    public void delete(String code){
        orderRepo.deleteById(code);
    }
}
