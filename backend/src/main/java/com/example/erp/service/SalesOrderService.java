package com.example.erp.service;

import com.example.erp.entity.ArRecord;
import com.example.erp.entity.Book;
import com.example.erp.entity.SalesOrder;
import com.example.erp.entity.SalesOrderItem;
import com.example.erp.entity.StockAdjustment;
import com.example.erp.repository.ArRecordRepository;
import com.example.erp.repository.BookRepository;
import com.example.erp.repository.SalesOrderRepository;
import com.example.erp.repository.StockAdjustmentRepository;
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
    private final StockAdjustmentRepository stockAdjustmentRepo;

    public SalesOrderService(SalesOrderRepository orderRepo,
                             BookRepository bookRepo,
                             ArRecordRepository arRepo,
                             StockAdjustmentRepository stockAdjustmentRepo) {
        this.orderRepo = orderRepo;
        this.bookRepo = bookRepo;
        this.arRepo = arRepo;
        this.stockAdjustmentRepo = stockAdjustmentRepo;
    }

    public Page<SalesOrder> list(Pageable pageable) {
        return orderRepo.findAll(pageable);
    }

    public SalesOrder get(String code) {
        return orderRepo.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("SalesOrder not found"));
    }

    public SalesOrder createOrUpdate(SalesOrder order) {
        boolean existed = orderRepo.existsById(order.getCode());
        SalesOrder before = existed ? get(order.getCode()) : null;
        String oldStatus = before == null ? "草稿" : before.getStatus();

        if (order.getCreatedAt() == null) {
            order.setCreatedAt(LocalDateTime.now());
        }

        // 计算金额
        BigDecimal total = BigDecimal.ZERO;
        if (order.getItems() != null) {
            for (SalesOrderItem item : order.getItems()) {
                if (item.getBook() != null && item.getBook().getSku() != null) {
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
        if (order.getStatus() == null) {
            order.setStatus("草稿");
        }

        SalesOrder saved = orderRepo.save(order);

        // 草稿 -> 完成：扣减库存 & 生成 AR
        if (!"完成".equals(oldStatus) && "完成".equals(order.getStatus())) {
            // 扣减库存
            if (saved.getItems() != null) {
                for (SalesOrderItem item : saved.getItems()) {
                    Book b = item.getBook();
                    if (b.getStock() < item.getQty()) {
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

    public void delete(String code) {
        orderRepo.deleteById(code);
    }

    /**
     * 整单退款：
     * 1) 仅允许对状态为“完成”的订单执行；
     * 2) 为每个明细写入库存调整流水，并回滚 books.stock；
     * 3) 生成一条负金额 AR 记录用于冲销；
     * 4) 将订单状态改为“已退款”。
     */
    public SalesOrder refund(String code, String username) {
        SalesOrder so = get(code);
        if (!"完成".equals(so.getStatus())) {
            throw new IllegalStateException("仅已完成的订单才能退款");
        }
        if ("已退款".equals(so.getStatus())) {
            throw new IllegalStateException("订单已退款");
        }

        // 1. 回滚库存 + 库存调整流水
        if (so.getItems() != null) {
            for (SalesOrderItem item : so.getItems()) {
                Book b = item.getBook();
                if (b == null) continue;
                int qty = item.getQty();
                b.setStock(b.getStock() + qty);
                bookRepo.save(b);

                StockAdjustment sa = new StockAdjustment();
                sa.setBook(b);
                sa.setChangeQty(qty); // 退货视为入库
                sa.setReason("SALES_RETURN");
                sa.setRefCode(so.getCode());
                sa.setCreatedAt(LocalDateTime.now());
                sa.setCreatedBy(username);
                sa.setNote("Sales refund " + so.getCode());
                stockAdjustmentRepo.save(sa);
            }
        }

        // 2. 生成一条负金额 AR 记录
        ArRecord refundAr = new ArRecord();
        refundAr.setSalesOrderCode(so.getCode());
        refundAr.setAmount(so.getAmount() == null ? BigDecimal.ZERO : so.getAmount().negate());
        refundAr.setStatus("已退款");
        refundAr.setCreatedAt(LocalDateTime.now());
        arRepo.save(refundAr);

        // 3. 更新订单状态
        so.setStatus("已退款");
        return orderRepo.save(so);
    }
}
