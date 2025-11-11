package com.example.bookshop.controller;

import com.example.bookshop.common.ApiResponse;
import com.example.bookshop.dto.SalesOrderCreateReq;
import com.example.bookshop.entity.StockLedger;
import com.example.bookshop.repository.StockLedgerRepository;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final StockLedgerRepository ledgerRepo;
    public SalesController(StockLedgerRepository repo){ this.ledgerRepo = repo; }

    @PostMapping("/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> create(@RequestBody SalesOrderCreateReq req){
        long refId = Instant.now().toEpochMilli();
        Instant now = Instant.now();
        if (req.getItems()!=null) {
            for (var it : req.getItems()){
                StockLedger r = new StockLedger();
                r.setEventTime(now);
                r.setBookId(it.getBookId());
                r.setLocationId(req.getLocationId());
                r.setQtyChange(-(Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0))));
                r.setCost(Optional.ofNullable(it.getUnitPrice()).orElse(0.0));
                r.setReason("SO");
                r.setRefType("SO");
                r.setRefId(refId);
                ledgerRepo.save(r);
            }
        }
        Map<String,Object> data = new HashMap<>();
        data.put("id", refId);
        data.put("soNo", String.valueOf(refId));
        data.put("status", "CONFIRMED");
        return ApiResponse.ok(data);
    }

    @PostMapping("/orders/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Boolean> confirm(@PathVariable("id") Long id){
        return ApiResponse.ok(true);
    }

    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Page<Map<String,Object>>> list(@RequestParam(required=false) String soNo,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size){
        List<StockLedger> all = ledgerRepo.findAll();
        Map<Long, List<StockLedger>> grouped = all.stream()
                .filter(r -> "SO".equals(r.getReason()))
                .collect(Collectors.groupingBy(StockLedger::getRefId));
        List<Map<String,Object>> rows = new ArrayList<>();
        for (var e : grouped.entrySet()){
            Long ref = e.getKey();
            var list = e.getValue();
            double amount = list.stream().filter(r->Optional.ofNullable(r.getQtyChange()).orElse(0.0)<0)
                    .mapToDouble(r -> Math.abs(r.getQtyChange()*Optional.ofNullable(r.getCost()).orElse(0.0))).sum();
            Instant created = list.stream().map(StockLedger::getEventTime).min(Instant::compareTo).orElse(Instant.now());
            Map<String,Object> m = new HashMap<>();
            m.put("id", ref);
            m.put("soNo", String.valueOf(ref));
            m.put("createdTime", created);
            m.put("totalAmount", amount);
            m.put("status", "CONFIRMED");
            rows.add(m);
        }
        if (soNo!=null && !soNo.isBlank()){
            String k = soNo.toLowerCase();
            rows = rows.stream().filter(r -> String.valueOf(r.get("soNo")).toLowerCase().contains(k)).collect(Collectors.toList());
        }
        int from = Math.max(0, page*size);
        int to = Math.min(rows.size(), from+size);
        List<Map<String,Object>> content = from>=to? List.of(): rows.subList(from,to);
        Page<Map<String,Object>> result = new PageImpl<>(content, PageRequest.of(page,size), rows.size());
        return ApiResponse.ok(result);
    }
}

