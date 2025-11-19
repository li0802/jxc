package com.example.erp.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface StockCountSummary {
    String getCode();
    String getCreatedBy();
    LocalDateTime getCreatedAt();
    String getStatus();
    String getNote();
    Integer getTotalItems();
    Integer getTotalDiffQty();
    BigDecimal getTotalDiffAmount();
}
