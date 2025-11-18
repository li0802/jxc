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

    @GetMapping("/daily")
    public Map<String, Object> daily(@RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){
        List<SalesOrder> sales = soRepo.findAll();
        List<PurchaseOrder> purchase = poRepo.findAll();
        BigDecimal out = sales.stream()
                .filter(s -> s.getCreatedAt() != null
                        && s.getCreatedAt().toLocalDate().equals(date)
                        && "完成".equals(s.getStatus()))
                .map(SalesOrder::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal in = purchase.stream()
                .filter(p -> date.equals(p.getReceiveDate()))
                .map(PurchaseOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("date", date, "inbound", in, "outbound", out);
    }

    @GetMapping("/monthly")
    public Map<String, Object> monthly(@RequestParam("month") String month){
        YearMonth ym = YearMonth.parse(month);
        List<SalesOrder> sales = soRepo.findAll();
        List<PurchaseOrder> purchase = poRepo.findAll();
        BigDecimal out = sales.stream()
                .filter(s -> s.getCreatedAt() != null
                        && YearMonth.from(s.getCreatedAt()).equals(ym)
                        && "完成".equals(s.getStatus()))
                .map(SalesOrder::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal in = purchase.stream()
                .filter(p -> p.getReceiveDate() != null && YearMonth.from(p.getReceiveDate()).equals(ym))
                .map(PurchaseOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
        List<PurchaseOrder> all = poRepo.findAll();
        Map<String, StatAgg> agg = new LinkedHashMap<>();

        for (PurchaseOrder po : all) {
            if (po.getReceiveDate() == null) continue;
            LocalDate d = po.getReceiveDate();
            if (d.isBefore(from) || d.isAfter(to)) continue;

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
        List<SalesOrder> all = soRepo.findAll();
        Map<String, StatAgg> agg = new LinkedHashMap<>();

        for (SalesOrder so : all) {
            if (so.getCreatedAt() == null) continue;
            if (!"完成".equals(so.getStatus())) continue;
            LocalDate d = so.getCreatedAt().toLocalDate();
            if (d.isBefore(from) || d.isAfter(to)) continue;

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
