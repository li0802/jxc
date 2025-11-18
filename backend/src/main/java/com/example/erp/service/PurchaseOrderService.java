package com.example.erp.service;

import com.example.erp.entity.ApRecord;
import com.example.erp.entity.Book;
import com.example.erp.entity.PurchaseOrder;
import com.example.erp.entity.PurchaseOrderItem;
import com.example.erp.entity.Supplier;
import com.example.erp.entity.SupplierBook;
import com.example.erp.repository.ApRecordRepository;
import com.example.erp.repository.BookRepository;
import com.example.erp.repository.PurchaseOrderRepository;
import com.example.erp.repository.SupplierBookRepository;
import com.example.erp.repository.SupplierRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository orderRepo;
    private final SupplierRepository supplierRepo;
    private final BookRepository bookRepo;
    private final ApRecordRepository apRepo;
    private final SupplierBookRepository supplierBookRepo;

    public PurchaseOrderService(PurchaseOrderRepository orderRepo,
                                SupplierRepository supplierRepo,
                                BookRepository bookRepo,
                                ApRecordRepository apRepo,
                                SupplierBookRepository supplierBookRepo) {
        this.orderRepo = orderRepo;
        this.supplierRepo = supplierRepo;
        this.bookRepo = bookRepo;
        this.apRepo = apRepo;
        this.supplierBookRepo = supplierBookRepo;
    }

    public Page<PurchaseOrder> list(Pageable pageable) {
        return orderRepo.findAll(pageable);
    }

    public PurchaseOrder get(String code) {
        return orderRepo.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("PurchaseOrder not found"));
    }

    public PurchaseOrder create(PurchaseOrder order) {
        // 自动生成单号：CGyyyyMMddNNN
        if (order.getCode() == null || order.getCode().isBlank()) {
            order.setCode(nextCode());
        }
        if (order.getSupplier() != null && order.getSupplier().getId() != null) {
            Supplier s = supplierRepo.findById(order.getSupplier().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Supplier not found"));
            order.setSupplier(s);
        }
        if (order.getReceiveDate() == null) {
            order.setReceiveDate(LocalDate.now());
        }

        // 计算 totalAmount（如有明细则按明细计算，否则沿用传入值）
        BigDecimal total = BigDecimal.ZERO;
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (PurchaseOrderItem item : order.getItems()) {
                // 优先用 supplierBook 绑定，如果没有则用 sku 查书
                if (item.getSupplierBook() != null && item.getSupplierBook().getId() != null) {
                    SupplierBook sb = supplierBookRepo.findById(item.getSupplierBook().getId())
                            .orElseThrow(() -> new EntityNotFoundException("SupplierBook not found: " + item.getSupplierBook().getId()));
                    item.setSupplierBook(sb);
                    item.setBook(sb.getBook());
                } else if (item.getBook() != null && item.getBook().getSku() != null) {
                    Book b = bookRepo.findBySku(item.getBook().getSku())
                            .orElseThrow(() -> new EntityNotFoundException("Book not found: " + item.getBook().getSku()));
                    item.setBook(b);
                }
                BigDecimal line = item.getPrice().multiply(BigDecimal.valueOf(item.getQty()));
                total = total.add(line);
                item.setOrder(order);

                // 入库：增加库存
                Book b = item.getBook();
                b.setStock(b.getStock() + item.getQty());
                bookRepo.save(b);
            }
            order.setTotalAmount(total);
        } else {
            if (order.getTotalAmount() == null) {
                order.setTotalAmount(BigDecimal.ZERO);
            }
        }

        if (order.getStatus() == null) {
            order.setStatus("未付款");
        }
        PurchaseOrder saved = orderRepo.save(order);

        // 生成 AP 记录
        ApRecord ap = new ApRecord();
        ap.setPurchaseOrderCode(saved.getCode());
        ap.setAmount(saved.getTotalAmount());
        ap.setStatus("未付款");
        ap.setCreatedAt(LocalDateTime.now());
        apRepo.save(ap);

        return saved;
    }

    public PurchaseOrder update(String code, PurchaseOrder order) {
        PurchaseOrder exist = get(code);
        // 更新基础字段
        if (order.getSupplier() != null && order.getSupplier().getId() != null) {
            Supplier s = supplierRepo.findById(order.getSupplier().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Supplier not found"));
            exist.setSupplier(s);
        }
        if (order.getReceiveDate() != null) {
            exist.setReceiveDate(order.getReceiveDate());
        }
        if (order.getTotalAmount() != null) {
            exist.setTotalAmount(order.getTotalAmount());
        }
        if (order.getStatus() != null) {
            exist.setStatus(order.getStatus());
        }
        return orderRepo.save(exist);
    }

    public void delete(String code) {
        // 依赖数据库外键 ON DELETE CASCADE 自动清理 AP 记录
        orderRepo.deleteById(code);
    }

    public PurchaseOrder pay(String code) {
        PurchaseOrder po = get(code);
        po.setStatus("已完成");
        // 标记 AP 为已付款
        apRepo.findFirstByPurchaseOrderCodeOrderByIdDesc(code).ifPresent(ap -> {
            ap.setStatus("已付款");
            ap.setPaidAt(LocalDateTime.now());
            apRepo.save(ap);
        });
        return orderRepo.save(po);
    }

    private String nextCode() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "CG" + date;
        PurchaseOrder latest = orderRepo.findTopByCodeStartingWithOrderByCodeDesc(prefix);
        int seq = 1;
        if (latest != null && latest.getCode() != null && latest.getCode().length() >= prefix.length()) {
            try {
                String tail = latest.getCode().substring(prefix.length());
                seq = Integer.parseInt(tail) + 1;
            } catch (Exception ignored) {
            }
        }
        return prefix + String.format("%03d", seq);
    }
}
