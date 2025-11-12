package com.example.bookshop.controller;

import com.example.bookshop.common.ApiResponse;
import com.example.bookshop.dto.SalesOrderCreateReq;
import com.example.bookshop.entity.*;
import com.example.bookshop.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final StockLedgerRepository ledgerRepo;
    private final SalesOrderRepository orderRepo;
    private final SalesOrderItemRepository itemRepo;
    private final CustomerRepository customerRepo;
    private final BookRepository bookRepo;

    public SalesController(StockLedgerRepository repo,
                           SalesOrderRepository orderRepo,
                           SalesOrderItemRepository itemRepo,
                           CustomerRepository customerRepo,
                           BookRepository bookRepo){
        this.ledgerRepo = repo;
        this.orderRepo = orderRepo;
        this.itemRepo = itemRepo;
        this.customerRepo = customerRepo;
        this.bookRepo = bookRepo;
    }

    @PostMapping("/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String,Object>> create(@RequestBody SalesOrderCreateReq req){
        Instant now = Instant.now();
        SalesOrder order = new SalesOrder();
        order.setCustomerId(req.getCustomerId());
        order.setLocationId(req.getLocationId());
        order.setStatus("DRAFT");
        order.setCreatedAt(now);
        order = orderRepo.save(order);
        if (order.getSoNo()==null || order.getSoNo().isBlank()){
            order.setSoNo(String.valueOf(order.getId()));
            orderRepo.save(order);
        }
        if (req.getItems()!=null){
            for (var it : req.getItems()){
                SalesOrderItem item = new SalesOrderItem();
                item.setSoId(order.getId());
                item.setBookId(it.getBookId());
                item.setQty(Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0)));
                item.setUnitPrice(Optional.ofNullable(it.getUnitPrice()).orElse(0.0));
                item.setDiscount(Optional.ofNullable(it.getDiscount()).orElse(0.0));
                item.setTaxRate(Optional.ofNullable(it.getTaxRate()).orElse(0.0));
                itemRepo.save(item);
            }
        }
        Map<String,Object> data = new HashMap<>();
        data.put("id", order.getId());
        data.put("soNo", order.getSoNo());
        data.put("status", order.getStatus());
        return ApiResponse.ok(data);
    }

    @PostMapping("/orders/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Boolean> confirm(@PathVariable("id") Long id){
        SalesOrder order = orderRepo.findById(id).orElse(null);
        if (order==null){
            return ApiResponse.ok(false);
        }
        if (!"CONFIRMED".equalsIgnoreCase(Optional.ofNullable(order.getStatus()).orElse(""))){
            Instant now = Instant.now();
            var items = itemRepo.findBySoId(order.getId());
            for (var it : items){
                StockLedger r = new StockLedger();
                r.setEventTime(now);
                r.setBookId(it.getBookId());
                r.setLocationId(order.getLocationId());
                r.setQtyChange(-(Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0))));
                r.setCost(Optional.ofNullable(it.getUnitPrice()).orElse(0.0));
                r.setReason("SO");
                r.setRefType("SO");
                r.setRefId(order.getId());
                ledgerRepo.save(r);
            }
            order.setStatus("CONFIRMED");
            orderRepo.save(order);
        }
        return ApiResponse.ok(true);
    }

    @GetMapping("/orders")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Page<Map<String,Object>>> list(@RequestParam(required=false) String soNo,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<SalesOrder> orders = orderRepo.findAll(pageable);
        List<Map<String,Object>> rows = new ArrayList<>();
        if (!orders.isEmpty()){
            for (SalesOrder order : orders){
                rows.add(buildOrderRow(order));
            }
        } else {
            List<StockLedger> all = ledgerRepo.findAll();
            Map<Long, List<StockLedger>> grouped = all.stream()
                    .filter(r -> "SO".equals(r.getReason()))
                    .collect(Collectors.groupingBy(StockLedger::getRefId));
            for (var e : grouped.entrySet()){
                rows.add(buildFallbackRow(e.getKey(), e.getValue()));
            }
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

    @GetMapping("/orders/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ApiResponse<Map<String,Object>> detail(@PathVariable("id") Long id){
        Map<String,Object> data = new HashMap<>();
        var orderOpt = orderRepo.findById(id);
        if (orderOpt.isPresent()){
            SalesOrder order = orderOpt.get();
            data.put("id", order.getId());
            data.put("soNo", order.getSoNo());
            data.put("status", order.getStatus());
            data.put("customerId", order.getCustomerId());
            data.put("locationId", order.getLocationId());
            data.put("createdTime", order.getCreatedAt());
            if (order.getCustomerId()!=null){
                customerRepo.findById(order.getCustomerId()).ifPresent(c -> {
                    data.put("customerName", c.getName());
                    data.put("customerPhone", c.getPhone());
                    data.put("customerEmail", c.getEmail());
                });
            }
            List<Map<String,Object>> items = new ArrayList<>();
            double amount = 0;
            for (SalesOrderItem it : itemRepo.findBySoId(order.getId())){
                Map<String,Object> m = new HashMap<>();
                m.put("bookId", it.getBookId());
                m.put("qty", Optional.ofNullable(it.getQty()).orElse(0.0));
                m.put("unitPrice", Optional.ofNullable(it.getUnitPrice()).orElse(0.0));
                m.put("discount", Optional.ofNullable(it.getDiscount()).orElse(0.0));
                m.put("taxRate", Optional.ofNullable(it.getTaxRate()).orElse(0.0));
                if (it.getBookId()!=null){
                    bookRepo.findById(it.getBookId()).ifPresent(b -> m.put("title", b.getTitle()));
                }
                double line = Optional.ofNullable(it.getQty()).orElse(0.0)
                        * Optional.ofNullable(it.getUnitPrice()).orElse(0.0);
                amount += line;
                items.add(m);
            }
            data.put("items", items);
            data.put("totalAmount", amount);
            return ApiResponse.ok(data);
        }
        // fallback from ledger
        data.put("soNo", String.valueOf(id));
        List<Map<String,Object>> items = new ArrayList<>();
        double amount = 0;
        for (var r : ledgerRepo.findAll()){
            if ("SO".equals(r.getReason()) && Objects.equals(r.getRefId(), id)){
                Map<String,Object> m = new HashMap<>();
                m.put("bookId", r.getBookId());
                double qty = Optional.ofNullable(r.getQtyChange()).orElse(0.0);
                double price = Optional.ofNullable(r.getCost()).orElse(0.0);
                m.put("qty", Math.abs(qty));
                m.put("unitPrice", price);
                amount += Math.abs(qty * price);
                items.add(m);
            }
        }
        data.put("items", items);
        data.put("totalAmount", amount);
        return ApiResponse.ok(data);
    }

    private Map<String,Object> buildOrderRow(SalesOrder order){
        Map<String,Object> m = new HashMap<>();
        m.put("id", order.getId());
        m.put("soNo", Optional.ofNullable(order.getSoNo()).orElse(String.valueOf(order.getId())));
        m.put("status", Optional.ofNullable(order.getStatus()).orElse("DRAFT"));
        m.put("createdTime", order.getCreatedAt());
        if (order.getCustomerId()!=null){
            customerRepo.findById(order.getCustomerId()).ifPresent(c -> m.put("customerName", c.getName()));
        }
        m.putIfAbsent("customerName", "-");
        double amount = itemRepo.findBySoId(order.getId()).stream()
                .mapToDouble(it -> Math.abs(Optional.ofNullable(it.getQty()).orElse(0.0)
                        * Optional.ofNullable(it.getUnitPrice()).orElse(0.0))).sum();
        m.put("totalAmount", amount);
        return m;
    }

    private Map<String,Object> buildFallbackRow(Long ref, List<StockLedger> list){
        Map<String,Object> m = new HashMap<>();
        m.put("id", ref);
        m.put("soNo", String.valueOf(ref));
        m.put("status", "CONFIRMED");
        m.put("createdTime", list.stream().map(StockLedger::getEventTime).min(Instant::compareTo).orElse(null));
        double amount = list.stream().filter(r->Optional.ofNullable(r.getQtyChange()).orElse(0.0)<0)
                .mapToDouble(r -> Math.abs(r.getQtyChange()*Optional.ofNullable(r.getCost()).orElse(0.0))).sum();
        m.put("totalAmount", amount);
        m.put("customerName", "-");
        return m;
    }
}

