package com.example.erp.controller;

import com.example.erp.entity.PurchaseOrder;
import com.example.erp.entity.PurchaseOrderItem;
import com.example.erp.entity.SalesOrder;
import com.example.erp.entity.SalesOrderItem;
import com.example.erp.repository.PurchaseOrderRepository;
import com.example.erp.repository.SalesOrderRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportsController {

    private final PurchaseOrderRepository poRepo;
    private final SalesOrderRepository soRepo;

    public ReportsController(PurchaseOrderRepository poRepo, SalesOrderRepository soRepo) {
        this.poRepo = poRepo;
        this.soRepo = soRepo;
    }

    private BigDecimal zeroIfNull(BigDecimal val) {
        return val == null ? BigDecimal.ZERO : val;
    }

    @GetMapping("/daily")
    public Map<String, Object> daily(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){
        BigDecimal out = zeroIfNull(soRepo.sumAmountByStatusAndCreatedAtBetween(
                "完成", date.atStartOfDay(), date.atTime(LocalTime.MAX)));
        
        BigDecimal in = zeroIfNull(poRepo.sumTotalAmountByReceiveDateBetween(date, date));
        
        return Map.of("date", date, "inbound", in, "outbound", out);
    }

    @GetMapping("/monthly")
    public Map<String, Object> monthly(@RequestParam("month") String month){
        YearMonth ym = YearMonth.parse(month);
        
        BigDecimal out = zeroIfNull(soRepo.sumAmountByStatusAndCreatedAtBetween(
                "完成", ym.atDay(1).atStartOfDay(), ym.atEndOfMonth().atTime(LocalTime.MAX)));
        
        BigDecimal in = zeroIfNull(poRepo.sumTotalAmountByReceiveDateBetween(ym.atDay(1), ym.atEndOfMonth()));
        
        return Map.of("month", ym.toString(), "inbound", in, "outbound", out, "profit", out.subtract(in));
    }

    /**
     * 进货统计：按日期或月份聚合采购数量与金额
     */
    @GetMapping("/purchase-stats")
    public List<Map<String, Object>> purchaseStats(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "granularity", defaultValue = "day") String granularity
    ){
        List<PurchaseOrder> list = poRepo.findByReceiveDateBetween(from, to);
        Map<String, StatAgg> agg = new LinkedHashMap<>();

        for (PurchaseOrder po : list) {
            if (po.getReceiveDate() == null) continue;
            LocalDate d = po.getReceiveDate();
            // Date range is already filtered by DB, but double check if needed (not needed)

            String key = "month".equalsIgnoreCase(granularity)
                    ? YearMonth.from(d).toString()
                    : d.toString();

            StatAgg s = agg.computeIfAbsent(key, k -> new StatAgg());
            if (po.getItems() != null) {
                for (PurchaseOrderItem item : po.getItems()) {
                    s.qty += item.getQty();
                }
            }
            if (po.getTotalAmount() != null) {
                s.amount = s.amount.add(po.getTotalAmount());
            }
        }

        return agg.entrySet().stream()
                .map(e -> Map.<String, Object>of(
                        "date", e.getKey(),
                        "qty", e.getValue().qty,
                        "amount", e.getValue().amount
                ))
                .collect(Collectors.toList());
    }

    /**
     * 出货统计：按日期或月份聚合销售数量与金额（仅完成的订单）
     */
    @GetMapping("/sales-stats")
    public List<Map<String, Object>> salesStats(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "granularity", defaultValue = "day") String granularity
    ){
        List<SalesOrder> list = soRepo.findByStatusAndCreatedAtBetween(
                "完成", from.atStartOfDay(), to.atTime(LocalTime.MAX));
        
        Map<String, StatAgg> agg = new LinkedHashMap<>();

        for (SalesOrder so : list) {
            if (so.getCreatedAt() == null) continue;
            LocalDate d = so.getCreatedAt().toLocalDate();

            String key = "month".equalsIgnoreCase(granularity)
                    ? YearMonth.from(d).toString()
                    : d.toString();

            StatAgg s = agg.computeIfAbsent(key, k -> new StatAgg());
            if (so.getItems() != null) {
                for (SalesOrderItem item : so.getItems()) {
                    s.qty += item.getQty();
                }
            }
            if (so.getAmount() != null) {
                s.amount = s.amount.add(so.getAmount());
            }
        }

        return agg.entrySet().stream()
                .map(e -> Map.<String, Object>of(
                        "date", e.getKey(),
                        "qty", e.getValue().qty,
                        "amount", e.getValue().amount
                ))
                .collect(Collectors.toList());
    }

    private static class StatAgg {
        int qty;
        BigDecimal amount = BigDecimal.ZERO;
    }
}
