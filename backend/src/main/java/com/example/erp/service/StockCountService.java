package com.example.erp.service;

import com.example.erp.entity.Book;
import com.example.erp.entity.StockAdjustment;
import com.example.erp.entity.StockCount;
import com.example.erp.entity.StockCountItem;
import com.example.erp.repository.BookRepository;
import com.example.erp.repository.StockAdjustmentRepository;
import com.example.erp.repository.StockCountItemRepository;
import com.example.erp.repository.StockCountRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class StockCountService {

    private final StockCountRepository stockCountRepo;
    private final StockCountItemRepository itemRepo;
    private final StockAdjustmentRepository adjustmentRepo;
    private final BookRepository bookRepo;

    public StockCountService(StockCountRepository stockCountRepo,
                             StockCountItemRepository itemRepo,
                             StockAdjustmentRepository adjustmentRepo,
                             BookRepository bookRepo) {
        this.stockCountRepo = stockCountRepo;
        this.itemRepo = itemRepo;
        this.adjustmentRepo = adjustmentRepo;
        this.bookRepo = bookRepo;
    }

    public List<StockCount> list(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return stockCountRepo.findAllByOrderByCreatedAtDesc();
        }
        return stockCountRepo.findByStatusOrderByCreatedAtDesc(status);
    }

    public StockCount get(String code) {
        return stockCountRepo.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("StockCount not found"));
    }

    /**
     * 新建盘点单：为所有启用图书生成盘点明细快照
     */
    public StockCount start(String note, String username) {
        StockCount sc = new StockCount();
        sc.setCode(nextCode());
        sc.setCreatedAt(LocalDateTime.now());
        sc.setCreatedBy(username);
        sc.setStatus("COUNTING");
        sc.setNote(note);

        List<Book> books = bookRepo.findAll();
        List<StockCountItem> items = new ArrayList<>();
        for (Book b : books) {
            if (!b.isEnabled()) continue;
            StockCountItem it = new StockCountItem();
            it.setStockCount(sc);
            it.setBook(b);
            int qty = b.getStock();
            it.setSnapshotQty(qty);
            it.setCountedQty(qty);
            it.setDiffQty(0);
            it.setSnapshotPrice(b.getPrice());
            it.setDiffAmount(BigDecimal.ZERO);
            items.add(it);
        }
        sc.setItems(items);
        sc.setTotalItems(items.size());
        sc.setTotalDiffQty(0);
        sc.setTotalDiffAmount(BigDecimal.ZERO);

        return stockCountRepo.save(sc);
    }

    public StockCountItem updateItemQty(Long id, int countedQty) {
        StockCountItem item = itemRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("StockCountItem not found"));
        item.setCountedQty(countedQty);
        int diff = countedQty - item.getSnapshotQty();
        item.setDiffQty(diff);
        BigDecimal price = item.getSnapshotPrice() != null ? item.getSnapshotPrice() : BigDecimal.ZERO;
        item.setDiffAmount(price.multiply(BigDecimal.valueOf(diff)));
        return itemRepo.save(item);
    }

    /**
     * 确认盘点：回写 books.stock = countedQty，并生成库存调整流水
     */
    public StockCount confirm(String code, String username) {
        StockCount sc = get(code);
        List<StockCountItem> items = sc.getItems();
        if (items == null || items.isEmpty()) {
            return sc;
        }

        int totalDiffQty = 0;
        BigDecimal totalDiffAmount = BigDecimal.ZERO;

        for (StockCountItem item : items) {
            int diff = item.getCountedQty() - item.getSnapshotQty();
            item.setDiffQty(diff);
            BigDecimal price = item.getSnapshotPrice() != null ? item.getSnapshotPrice() : BigDecimal.ZERO;
            BigDecimal diffAmount = price.multiply(BigDecimal.valueOf(diff));
            item.setDiffAmount(diffAmount);

            totalDiffQty += diff;
            totalDiffAmount = totalDiffAmount.add(diffAmount);

            Book b = item.getBook();
            if (b != null) {
                // 先记录调整流水，再回写库存
                if (diff != 0) {
                    StockAdjustment sa = new StockAdjustment();
                    sa.setBook(b);
                    sa.setChangeQty(diff);
                    sa.setReason("STOCK_COUNT");
                    sa.setRefCode(sc.getCode());
                    sa.setCreatedAt(LocalDateTime.now());
                    sa.setCreatedBy(username);
                    sa.setNote("Stock count " + sc.getCode());
                    adjustmentRepo.save(sa);
                }
                b.setStock(item.getCountedQty());
                bookRepo.save(b);
            }
        }

        sc.setTotalItems(items.size());
        sc.setTotalDiffQty(totalDiffQty);
        sc.setTotalDiffAmount(totalDiffAmount);
        sc.setStatus("FINISHED");
        return stockCountRepo.save(sc);
    }

    private String nextCode() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "ST" + date;
        StockCount latest = stockCountRepo.findTopByCodeStartingWithOrderByCodeDesc(prefix);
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

