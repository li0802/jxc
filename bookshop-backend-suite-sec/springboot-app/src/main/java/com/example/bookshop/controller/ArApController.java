package com.example.bookshop.controller;

import com.example.bookshop.common.ApiResponse;
import com.example.bookshop.entity.StockLedger;
import com.example.bookshop.entity.ArPayment;
import com.example.bookshop.entity.ApPayment;
import com.example.bookshop.repository.StockLedgerRepository;
import com.example.bookshop.repository.ArPaymentRepository;
import com.example.bookshop.repository.ApPaymentRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class ArApController {
    private final StockLedgerRepository ledgerRepo;
    private final ArPaymentRepository arPayRepo;
    private final ApPaymentRepository apPayRepo;
    public ArApController(StockLedgerRepository repo, ArPaymentRepository arPayRepo, ApPaymentRepository apPayRepo){
        this.ledgerRepo = repo; this.arPayRepo = arPayRepo; this.apPayRepo = apPayRepo;
    }

    @GetMapping("/ar/bills")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Page<Map<String,Object>>> arList(@RequestParam(required=false) String status,
                                                        @RequestParam(required=false) Long soId,
                                                        @RequestParam(defaultValue="0") int page,
                                                        @RequestParam(defaultValue="20") int size){
        List<StockLedger> all = ledgerRepo.findAll().stream().filter(r->"SO".equals(r.getReason())).collect(Collectors.toList());
        Map<Long, List<StockLedger>> grouped = all.stream().collect(Collectors.groupingBy(StockLedger::getRefId));
        List<Map<String,Object>> rows = new ArrayList<>();
        for (var e : grouped.entrySet()){
            Long ref = e.getKey();
            var list = e.getValue();
            double amount = list.stream().filter(r->Optional.ofNullable(r.getQtyChange()).orElse(0.0)<0)
                    .mapToDouble(r -> Math.abs(r.getQtyChange()*Optional.ofNullable(r.getCost()).orElse(0.0))).sum();
            Map<String,Object> m = new HashMap<>();
            m.put("id", ref);
            m.put("soId", ref);
            double paid = arPayRepo.findBySoId(ref).stream().mapToDouble(p->Optional.ofNullable(p.getAmount()).orElse(0.0)).sum();
            double balance = Math.max(0, amount - paid);
            m.put("amount", amount);
            m.put("paidAmount", paid);
            m.put("balance", balance);
            m.put("status", balance <= 0 ? "PAID" : (paid>0?"PARTIAL":"OPEN"));
            rows.add(m);
        }
        if (soId!=null) rows = rows.stream().filter(r->Objects.equals(((Number)r.get("soId")).longValue(), soId)).collect(Collectors.toList());
        if (status!=null && !status.isBlank() && !"OPEN".equals(status)) rows = List.of();
        int from = Math.max(0, page*size);
        int to = Math.min(rows.size(), from+size);
        List<Map<String,Object>> content = from>=to? List.of(): rows.subList(from,to);
        return ApiResponse.ok(new PageImpl<>(content, PageRequest.of(page,size), rows.size()));
    }

    @PostMapping("/ar/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Boolean> arPay(@RequestBody Map<String,Object> req){
        Long soId = ((Number)req.get("billId")).longValue();
        double amount = ((Number)req.getOrDefault("amount", 0)).doubleValue();
        String method = String.valueOf(req.getOrDefault("method","CASH"));
        if (amount<=0) return ApiResponse.ok(false);
        ArPayment p = new ArPayment();
        p.setSoId(soId); p.setAmount(amount); p.setMethod(method); p.setCreatedTime(Instant.now());
        arPayRepo.save(p);
        return ApiResponse.ok(true);
    }

    @GetMapping("/ap/bills")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Page<Map<String,Object>>> apList(@RequestParam(required=false) String status,
                                                        @RequestParam(required=false) Long grnId,
                                                        @RequestParam(defaultValue="0") int page,
                                                        @RequestParam(defaultValue="20") int size){
        List<StockLedger> all = ledgerRepo.findAll().stream().filter(r->"GRN".equals(r.getReason())).collect(Collectors.toList());
        Map<Long, List<StockLedger>> grouped = all.stream().collect(Collectors.groupingBy(StockLedger::getRefId));
        List<Map<String,Object>> rows = new ArrayList<>();
        for (var e : grouped.entrySet()){
            Long ref = e.getKey();
            var list = e.getValue();
            double amount = list.stream().filter(r->Optional.ofNullable(r.getQtyChange()).orElse(0.0)>0)
                    .mapToDouble(r -> Math.abs(r.getQtyChange()*Optional.ofNullable(r.getCost()).orElse(0.0))).sum();
            Map<String,Object> m = new HashMap<>();
            m.put("id", ref);
            m.put("grnId", ref);
            double paid = apPayRepo.findByGrnId(ref).stream().mapToDouble(p->Optional.ofNullable(p.getAmount()).orElse(0.0)).sum();
            double balance = Math.max(0, amount - paid);
            m.put("amount", amount);
            m.put("paidAmount", paid);
            m.put("balance", balance);
            m.put("status", balance <= 0 ? "PAID" : (paid>0?"PARTIAL":"OPEN"));
            rows.add(m);
        }
        if (grnId!=null) rows = rows.stream().filter(r->Objects.equals(((Number)r.get("grnId")).longValue(), grnId)).collect(Collectors.toList());
        if (status!=null && !status.isBlank() && !"OPEN".equals(status)) rows = List.of();
        int from = Math.max(0, page*size);
        int to = Math.min(rows.size(), from+size);
        List<Map<String,Object>> content = from>=to? List.of(): rows.subList(from,to);
        return ApiResponse.ok(new PageImpl<>(content, PageRequest.of(page,size), rows.size()));
    }

    @PostMapping("/ap/payments")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Boolean> apPay(@RequestBody Map<String,Object> req){
        Long grnId = ((Number)req.get("billId")).longValue();
        double amount = ((Number)req.getOrDefault("amount", 0)).doubleValue();
        String method = String.valueOf(req.getOrDefault("method","BANK"));
        if (amount<=0) return ApiResponse.ok(false);
        ApPayment p = new ApPayment();
        p.setGrnId(grnId); p.setAmount(amount); p.setMethod(method); p.setCreatedTime(Instant.now());
        apPayRepo.save(p);
        return ApiResponse.ok(true);
    }
}
