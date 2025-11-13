package com.example.erp.controller;

import com.example.erp.entity.PurchaseOrder;
import com.example.erp.entity.SalesOrder;
import com.example.erp.repository.PurchaseOrderRepository;
import com.example.erp.repository.SalesOrderRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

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
                .filter(s -> s.getCreatedAt() != null && s.getCreatedAt().toLocalDate().equals(date))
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
                .filter(s -> s.getCreatedAt() != null && YearMonth.from(s.getCreatedAt()).equals(ym))
                .map(SalesOrder::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal in = purchase.stream()
                .filter(p -> p.getReceiveDate() != null && YearMonth.from(p.getReceiveDate()).equals(ym))
                .map(PurchaseOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("month", ym.toString(), "inbound", in, "outbound", out, "profit", out.subtract(in));
    }
}
